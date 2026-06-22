package ru.spbpu.oop.aggregator;

import ru.spbpu.oop.aggregator.api.ApiRegistry;
import ru.spbpu.oop.aggregator.cli.AutoModeRunner;
import ru.spbpu.oop.aggregator.cli.CliRunner;
import ru.spbpu.oop.aggregator.cli.InteractiveModeRunner;

public class Main {
    public static void main(String[] args) {
        ApiRegistry registry = ApiRegistry.createDefault();
        CliRunner runner = (args.length == 0)
                ? new InteractiveModeRunner(registry)
                : new AutoModeRunner(registry, args);
        try {
            runner.run();
        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
        }
    }
}