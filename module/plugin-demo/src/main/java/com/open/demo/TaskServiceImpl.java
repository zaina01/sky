package com.open.demo;


import com.sky.base.service.JsonConverter;
import com.sky.base.service.LogMessage;
import com.sky.base.service.PluginDataInteraction;
import com.sky.base.service.TaskService;

import java.util.List;

public class TaskServiceImpl implements TaskService<Cat> {
    private final PluginDataInteraction pluginDataInteraction;
    private final JsonConverter jsonConverter;

    public TaskServiceImpl(JsonConverter jsonConverter, PluginDataInteraction pluginDataInteraction) {
        this.pluginDataInteraction = pluginDataInteraction;
        this.jsonConverter = jsonConverter;
    }

    @Override
    public void run(LogMessage logMessage) {
        logMessage.print("demo");
        System.out.println(logMessage);
    }

    @Override
    public List<Cat> getAccounts() {
        String list = pluginDataInteraction.selectAll("demo");
        return jsonConverter.parseArray(list, Cat.class);
    }

    @Override
    public Cat getAccount(String id) {
        String demo = pluginDataInteraction.select("demo", id);
        return jsonConverter.parseObject(demo, Cat.class);
    }

    @Override
    public boolean addAccount(Cat cat) {
        Integer id = cat.getId();
        String jsonString = jsonConverter.toJSONString(cat);
        int i = pluginDataInteraction.insert("demo", String.valueOf(id), jsonString);
        return i > 0;
    }

    @Override
    public boolean deleteAccount(String id) {
        int demo = pluginDataInteraction.delete("demo", id);
        return demo > 0;
    }

}