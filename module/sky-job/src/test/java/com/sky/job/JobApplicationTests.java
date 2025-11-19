package com.sky.job;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sky.job.domain.JobLog;
import com.sky.job.domain.PluginData;
import com.sky.job.service.PluginDataService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.stream.Collectors;

@SpringBootTest
class JobApplicationTests {

    @Autowired
    private PluginDataService pluginDataService;
    private ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void add() throws JsonProcessingException {
       PluginData pluginData = new PluginData();
       pluginData.setJobId(1L);
       pluginData.setPluginDataName("user");
       pluginData.setPluginKey("小白");
        JobLog  jobLog = new JobLog();
        jobLog.setJobName("小白");
        jobLog.setJobMessage("222");
        String s = objectMapper.writeValueAsString(jobLog);

        pluginData.setJson(s);

        pluginDataService.insertPluginData(pluginData);

    }
    @Test
    void select() throws JsonProcessingException {
        PluginData data = pluginDataService.selectPluginDataById(1L);
        System.out.println(data);
        String json = data.getJson();
        JobLog jobLog = objectMapper.readValue(json, JobLog.class);
        System.out.println(jobLog);
    }
    @Test
    void selectAll() throws JsonProcessingException {
        PluginData pluginData = new PluginData();
        pluginData.setJobId(1L);
        pluginData.setPluginDataName("user");
        List<PluginData> pluginDataList = pluginDataService.selectPluginDataList(pluginData);
        System.out.println(pluginDataList);

        String collect = pluginDataList.stream().map(PluginData::getJson).collect(Collectors.joining(","));
        System.out.println(collect);
        collect="["+collect+"]";
        System.out.println(collect);
        List<JobLog> jobLogs = objectMapper.readValue(collect, new TypeReference<List<JobLog>>() {
        });
        System.out.println(jobLogs);

    }

}
