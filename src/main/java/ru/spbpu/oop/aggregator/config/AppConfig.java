package ru.spbpu.oop.aggregator.config;

import java.util.List;

public class AppConfig {
    private final List<String> apis;
    private final String format;
    private final String outputFile;
    private final boolean append;
    private final int maxThreads;
    private final int intervalSeconds;

    public AppConfig(List<String> apis, String format, String outputFile,
                     boolean append, int maxThreads, int intervalSeconds) {
        this.apis = apis;
        this.format = format;
        this.outputFile = outputFile;
        this.append = append;
        this.maxThreads = maxThreads;
        this.intervalSeconds = intervalSeconds;
    }

    public List<String> getApis()        { return apis; }
    public String getFormat()            { return format; }
    public String getOutputFile()        { return outputFile; }
    public boolean isAppend()            { return append; }
    public int getMaxThreads()           { return maxThreads; }
    public int getIntervalSeconds()      { return intervalSeconds; }
}