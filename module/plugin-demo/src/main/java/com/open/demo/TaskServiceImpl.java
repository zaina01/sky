package com.open.demo;


import com.sky.base.service.*;

import java.util.List;

public class TaskServiceImpl implements TaskService<Cat> {
    private PluginDataInteraction pluginDataInteraction;
    private JsonConverter jsonConverter;

    @Override
    public void run(LogMessage logMessage) {
        logMessage.print("demo");
        logMessage.carryTimePrintln("demo");
        logMessage.pushMessage("demo");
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

    @Override
    public void setPluginContext(PluginContext pluginContext) {
        this.pluginDataInteraction = pluginContext.getService(PluginDataInteraction.class);
        this.jsonConverter = pluginContext.getService(JsonConverter.class);
    }
}