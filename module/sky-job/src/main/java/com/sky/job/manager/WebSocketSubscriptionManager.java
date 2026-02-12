package com.sky.job.manager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class WebSocketSubscriptionManager {
    private static final Logger log = LoggerFactory.getLogger(WebSocketSubscriptionManager.class);
    // 主存储：subscriptionId -> Subscription
    private final Map<String, Subscription> subscriptionStore = new ConcurrentHashMap<>();

    // 索引1：taskId -> Set<subscriptionId> (用于快速查找任务的所有订阅)
    private final Map<String, Set<String>> taskSubscriptionsIndex = new ConcurrentHashMap<>();

    // 索引2：sessionId -> Set<subscriptionId> (用于快速查找会话的所有订阅)
    private final Map<String, Set<String>> sessionSubscriptionsIndex = new ConcurrentHashMap<>();

    // 索引3：sessionId-taskId复合键 -> subscriptionId (用于快速检查会话是否订阅任务)
    // 根据图中格式，一个会话对同一任务只能有一个订阅
    private final Map<String, String> sessionTaskSubscriptionIndex = new ConcurrentHashMap<>();

    // 辅助方法：生成复合键
    private String getSessionTaskKey(String sessionId, String taskId) {
        return sessionId + ":" + taskId;
    }

    /**
     * 生成唯一订阅ID
     */
    private String generateSubscriptionId(String sessionId, String subId) {
        return sessionId + "_" + subId;
    }

    /**
     * 订阅任务
     * 根据STOMP协议，需要返回订阅ID给客户端
     *
     * @return 订阅ID，如果已订阅则返回已存在的订阅ID
     */
    public String subscribe(String sessionId, String userId, String taskId,String subId) {
        if (sessionId == null || sessionId.isEmpty() ||
                userId == null || userId.isEmpty() ||
                taskId == null || taskId.isEmpty()) {
            throw new IllegalArgumentException("sessionId, userId, taskId 不能为空");
        }

        // 检查是否已订阅（同一会话对同一任务只能订阅一次）
        String sessionTaskKey = getSessionTaskKey(sessionId, taskId);
        String existingSubscriptionId = sessionTaskSubscriptionIndex.get(sessionTaskKey);

        if (existingSubscriptionId != null) {
            log.debug("会话 {} 已订阅任务 {}，订阅ID：{}", sessionId, taskId, existingSubscriptionId);
            return existingSubscriptionId; // 返回已存在的订阅ID
        }

        // 创建订阅
        String subscriptionId = generateSubscriptionId(sessionId, subId);
        LocalDateTime now = LocalDateTime.now();

        Subscription subscription = Subscription.builder()
                .subscriptionId(subscriptionId)
                .sessionId(sessionId)
                .userId(userId)
                .taskId(taskId)
                .subscribeTime(now)
                .lastUpdateTime(now)
                .build();

        // 添加到主存储
        subscriptionStore.put(subscriptionId, subscription);

        // 更新所有索引
        addToIndices(subscriptionId, sessionId, userId, taskId);

        log.info("新订阅创建 - 会话: {}, 用户: {}, 任务: {}, 订阅ID: {}",
                sessionId, userId, taskId, subscriptionId);

        return subscriptionId;
    }

    /**
     * 取消订阅
     *
     * @return 是否成功取消
     */
    public boolean unsubscribe(String sessionId,String subId) {
        if (sessionId == null || sessionId.isEmpty() ||
                subId == null || subId.isEmpty()) {
            return false;
        }
        String subscriptionId=generateSubscriptionId(sessionId, subId);
        return unsubscribe(subscriptionId);
    }

    /**
     * 取消订阅
     *
     * @return 是否成功取消
     */
    public boolean unsubscribe(String subscriptionId) {
        if (subscriptionId == null || subscriptionId.isEmpty()) {
            return false;
        }
        Subscription subscription = subscriptionStore.remove(subscriptionId);
        if (subscription == null) {
            log.warn("unsubscribe失败 订阅不存在: {}", subscriptionId);
            return false;
        }

        // 从所有索引中移除
        removeFromIndices(subscriptionId,
                subscription.getSessionId(),
                subscription.getTaskId());

        log.info("订阅已取消 - 订阅ID: {}, 会话: {}, 任务: {}",
                subscriptionId, subscription.getSessionId(), subscription.getTaskId());

        return true;
    }

    /**
     * 按会话和任务取消订阅
     * 根据STOMP的UNSUBSCRIBE帧需要订阅ID，这里提供按会话和任务取消
     */
    public boolean unsubscribeBySessionAndTask(String sessionId, String taskId) {
        if (sessionId == null || sessionId.isEmpty() ||
                taskId == null || taskId.isEmpty()) {
            return false;
        }

        String sessionTaskKey = getSessionTaskKey(sessionId, taskId);
        String subscriptionId = sessionTaskSubscriptionIndex.get(sessionTaskKey);

        if (subscriptionId == null) {
            log.debug("会话 {} 未订阅任务 {}", sessionId, taskId);
            return false;
        }

        return unsubscribe(subscriptionId);
    }

    /**
     * 取消会话的所有订阅（连接断开时调用）
     */
    public int unsubscribeAllBySession(String sessionId) {
        if (sessionId == null || sessionId.isEmpty()) {
            return 0;
        }

        Set<String> subscriptionIds = sessionSubscriptionsIndex.get(sessionId);
        if (subscriptionIds == null || subscriptionIds.isEmpty()) {
            log.debug("会话 {} 无订阅记录", sessionId);
            return 0;
        }

        int count = 0;
        // 复制一份避免并发修改
        List<String> idsToRemove = new ArrayList<>(subscriptionIds);

        for (String subscriptionId : idsToRemove) {
            if (unsubscribe(subscriptionId)) {
                count++;
            }
        }

        log.info("已取消会话 {} 的所有 {} 个订阅", sessionId, count);
        return count;
    }

    /**
     * 检查任务是否有订阅者
     */
    public boolean hasSubscribersForTask(String taskId) {
        if (taskId == null || taskId.isEmpty()) {
            return false;
        }

        Set<String> subscriptionIds = taskSubscriptionsIndex.get(taskId);
        return subscriptionIds != null && !subscriptionIds.isEmpty();
    }

    /**
     * 获取任务的所有订阅者（去重的用户列表）
     */
    public Set<String> getSubscribersForTask(String taskId) {
        if (taskId == null || taskId.isEmpty()) {
            return Collections.emptySet();
        }

        Set<String> subscriptionIds = taskSubscriptionsIndex.get(taskId);
        if (subscriptionIds == null || subscriptionIds.isEmpty()) {
            return Collections.emptySet();
        }

        Set<String> subscribers = new HashSet<>();
        for (String subscriptionId : subscriptionIds) {
            Subscription subscription = subscriptionStore.get(subscriptionId);
            if (subscription != null) {
                subscribers.add(subscription.getUserId());
            }
        }

        return Collections.unmodifiableSet(subscribers);
    }

    /**
     * 检查会话是否订阅了某个任务
     * 这是根据图中STOMP订阅的关键查询
     */
    public boolean isSessionSubscribedToTask(String sessionId, String taskId) {
        if (sessionId == null || sessionId.isEmpty() ||
                taskId == null || taskId.isEmpty()) {
            return false;
        }

        String sessionTaskKey = getSessionTaskKey(sessionId, taskId);
        return sessionTaskSubscriptionIndex.containsKey(sessionTaskKey);
    }

    /**
     * 获取会话的订阅ID（根据任务）
     * 用于构建STOMP UNSUBSCRIBE帧
     */
    public String getSubscriptionId(String sessionId, String taskId) {
        if (sessionId == null || sessionId.isEmpty() ||
                taskId == null || taskId.isEmpty()) {
            return null;
        }

        String sessionTaskKey = getSessionTaskKey(sessionId, taskId);
        return sessionTaskSubscriptionIndex.get(sessionTaskKey);
    }

    /**
     * 获取会话的所有订阅任务ID
     */
    public Set<String> getTasksForSession(String sessionId) {
        if (sessionId == null || sessionId.isEmpty()) {
            return Collections.emptySet();
        }

        Set<String> subscriptionIds = sessionSubscriptionsIndex.get(sessionId);
        if (subscriptionIds == null || subscriptionIds.isEmpty()) {
            return Collections.emptySet();
        }

        Set<String> tasks = new HashSet<>();
        for (String subscriptionId : subscriptionIds) {
            Subscription subscription = subscriptionStore.get(subscriptionId);
            if (subscription != null) {
                tasks.add(subscription.getTaskId());
            }
        }

        return Collections.unmodifiableSet(tasks);
    }

    /**
     * 清理过期订阅（可选，用于维护）
     */
    public int cleanupExpiredSubscriptions(Duration maxAge) {
        LocalDateTime expireBefore = LocalDateTime.now().minus(maxAge);

        List<String> expiredIds = subscriptionStore.values().stream()
                .filter(sub -> sub.getLastUpdateTime().isBefore(expireBefore))
                .map(Subscription::getSubscriptionId)
                .collect(Collectors.toList());

        int count = 0;
        for (String subscriptionId : expiredIds) {
            if (unsubscribe(subscriptionId)) {
                count++;
            }
        }

        log.info("清理了 {} 个过期订阅", count);
        return count;
    }

    /**
     * 获取订阅统计信息
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalSubscriptions", subscriptionStore.size());
        stats.put("totalTasks", taskSubscriptionsIndex.size());
        stats.put("totalSessions", sessionSubscriptionsIndex.size());
        stats.put("totalSessionTaskPairs", sessionTaskSubscriptionIndex.size());
        return stats;
    }

    // 私有辅助方法：添加到索引
    private void addToIndices(String subscriptionId, String sessionId, String userId, String taskId) {
        // taskId -> subscriptionId
        taskSubscriptionsIndex.computeIfAbsent(taskId, k -> ConcurrentHashMap.newKeySet())
                .add(subscriptionId);

        // sessionId -> subscriptionId
        sessionSubscriptionsIndex.computeIfAbsent(sessionId, k -> ConcurrentHashMap.newKeySet())
                .add(subscriptionId);

        // sessionId:taskId -> subscriptionId (根据STOMP，一个会话对同一任务只有一个订阅)
        String sessionTaskKey = getSessionTaskKey(sessionId, taskId);
        sessionTaskSubscriptionIndex.put(sessionTaskKey, subscriptionId);

        log.debug("添加到索引 - 订阅ID: {}, 会话: {}, 任务: {}", subscriptionId, sessionId, taskId);
    }

    // 私有辅助方法：从索引移除
    private void removeFromIndices(String subscriptionId, String sessionId, String taskId) {
        // taskId -> subscriptionId
        Set<String> taskSubs = taskSubscriptionsIndex.get(taskId);
        if (taskSubs != null) {
            taskSubs.remove(subscriptionId);
            if (taskSubs.isEmpty()) {
                taskSubscriptionsIndex.remove(taskId);
            }
        }

        // sessionId -> subscriptionId
        Set<String> sessionSubs = sessionSubscriptionsIndex.get(sessionId);
        if (sessionSubs != null) {
            sessionSubs.remove(subscriptionId);
            if (sessionSubs.isEmpty()) {
                sessionSubscriptionsIndex.remove(sessionId);
            }
        }

        // sessionId:taskId -> subscriptionId
        String sessionTaskKey = getSessionTaskKey(sessionId, taskId);
        sessionTaskSubscriptionIndex.remove(sessionTaskKey);

        log.debug("从索引移除 - 订阅ID: {}, 会话: {}, 任务: {}", subscriptionId, sessionId, taskId);
    }

    public static class Subscription {
        private final String subscriptionId;
        private final String sessionId;
        private final String userId;
        private final String taskId;
        private final LocalDateTime subscribeTime;
        private final LocalDateTime lastUpdateTime;

        public static class Builder {
            private String subscriptionId;
            private String sessionId;
            private String userId;
            private String taskId;
            private LocalDateTime subscribeTime;
            private LocalDateTime lastUpdateTime;

            public Builder subscriptionId(String subscriptionId) {
                this.subscriptionId = subscriptionId;
                return this;
            }

            public Builder sessionId(String sessionId) {
                this.sessionId = sessionId;
                return this;
            }

            public Builder userId(String userId) {
                this.userId = userId;
                return this;
            }

            public Builder taskId(String taskId) {
                this.taskId = taskId;
                return this;
            }

            public Builder subscribeTime(LocalDateTime subscribeTime) {
                this.subscribeTime = subscribeTime;
                return this;
            }

            public Builder lastUpdateTime(LocalDateTime lastUpdateTime) {
                this.lastUpdateTime = lastUpdateTime;
                return this;
            }

            public Subscription build() {
                return new Subscription(subscriptionId, sessionId, userId, taskId, subscribeTime, lastUpdateTime);
            }
        }

        public static Builder builder() {
            return new Builder();
        }

        private Subscription(String subscriptionId, String sessionId, String userId, String taskId, LocalDateTime subscribeTime, LocalDateTime lastUpdateTime) {
            this.subscriptionId = subscriptionId;
            this.sessionId = sessionId;
            this.userId = userId;
            this.taskId = taskId;
            this.subscribeTime = subscribeTime;
            this.lastUpdateTime = lastUpdateTime;
        }

        public String getSubscriptionId() {
            return subscriptionId;
        }

        public String getSessionId() {
            return sessionId;
        }

        public String getUserId() {
            return userId;
        }

        public String getTaskId() {
            return taskId;
        }

        public LocalDateTime getSubscribeTime() {
            return subscribeTime;
        }

        public LocalDateTime getLastUpdateTime() {
            return lastUpdateTime;
        }

        @Override
        public String toString() {
            return "Subscription{" +
                    "subscriptionId='" + subscriptionId + '\'' +
                    ", sessionId='" + sessionId + '\'' +
                    ", userId='" + userId + '\'' +
                    ", taskId='" + taskId + '\'' +
                    ", subscribeTime=" + subscribeTime +
                    ", lastUpdateTime=" + lastUpdateTime +
                    '}';
        }
    }

}
