package com.open.demo;



import com.sky.base.constant.Scope;
import com.sky.base.service.LogMessage;
import com.sky.base.service.PluginContext;
import com.sky.base.service.PluginDataInteraction;
import com.sky.base.service.TaskService;
import io.github.zaina01.request.json.Json;

import java.util.List;

public class TaskServiceImpl implements TaskService<Cat> {
    private PluginDataInteraction pluginDataInteraction;

    @Override
    public void run() {
        LogMessage logMessage = Scope.CURRENT_LOG_MESSAGE.get();
        logMessage.print("demo");
        for (int i = 0; i < 60; i++) {
            logMessage.carryTimePrintln("demo");
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        logMessage.carryTimePrintln("demo");
//        logMessage.pushMessage("demo");
    }

    @Override
    public List<Cat> getAccounts() {
        String list = pluginDataInteraction.selectAll("demo");
        return Json.parseArray(list, Cat.class);
    }

    @Override
    public Cat getAccount(String id) {
        String demo = pluginDataInteraction.select("demo", id);
        return Json.parseObject(demo, Cat.class);
    }

    @Override
    public boolean addAccount(Cat cat) {
        Integer id = cat.getId();
        String jsonString = Json.toJSONString(cat);
        int i = pluginDataInteraction.insert("demo", String.valueOf(id), jsonString);
        return i > 0;
    }

    @Override
    public boolean deleteAccount(String id) {
        int demo = pluginDataInteraction.delete("demo", id);
        return demo > 0;
    }

    @Override
    public void setPluginContext(PluginContext pluginContext) {
        this.pluginDataInteraction = pluginContext.getService(PluginDataInteraction.class);
    }
}