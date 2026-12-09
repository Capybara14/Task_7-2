package task;

import org.apache.commons.cli.*;

import java.awt.*;
import java.util.Locale;
import org.apache.commons.cli.*;
import ru.vsu.cs.util.ArrayUtils;

import java.awt.Font;
import java.io.FileNotFoundException;
import java.io.PrintStream;

public class Main {
    public static final String PROGRAM_NAME_IN_HELP = "program (-h | -w [-i <in-file>] | -i <in-file> [-o <out-file>])";

    public static void winMain(String inputFile) throws Exception {
        Locale.setDefault(Locale.ROOT);
        ru.vsu.cs.util.SwingUtils.setDefaultFont(Font.SANS_SERIF, 18);

        /* Создаем и показываем окно */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                FrameMain frame = new FrameMain();
                if (inputFile != null) {
                    frame.loadInputFromFile(inputFile);
                }
                frame.setVisible(true);
            }
        });
    }


    public static void main(String[] args) throws Exception {
        Options options = createOptions();
        CommandLine cmdLine = null;

        try {
            cmdLine = new DefaultParser().parse(options, args);
        } catch (ParseException e) {
            System.err.println(e.getMessage());
            printHelp(options);
            System.exit(1);
        }

        if (cmdLine.hasOption("h")) {
            printHelp(options);
            return;
        }
        if (cmdLine.hasOption("w")) {
            winMain(cmdLine.getOptionValue("i"));
            return;
        }
        if (!cmdLine.hasOption("i")) {
            System.err.println("Не задан входной файл");
            printHelp(options);
            System.exit(1);
        }

        int[] arr = readInputOrExit(cmdLine.getOptionValue("i"));
        int result = Task.solution(arr);

        PrintStream out = cmdLine.hasOption("o") ? new PrintStream(cmdLine.getOptionValue("o")) : System.out;
        out.println(result);
        if (out != System.out) {
            out.close();
        }
    }

    public static Options createOptions() {
        Options options = new Options();
        options.addOption("i", "input-file", true, "Входной файл: массив в первой строке");
        options.addOption("o", "output-file", true, "Выходной файл (без него ответ печатается на экран)");
        options.addOption("w", "window", false, "Оконный интерфейс (с -i массив загружается из файла)");
        options.addOption("h", "help", false, "Эта справка");
        return options;
    }
    public static void printHelp(Options options) {
        new HelpFormatter().printHelp(PROGRAM_NAME_IN_HELP, options);
    }

    public static int[] readInputOrExit(String inputFile) {
        int[] arr = null;
        try {
            arr = ArrayUtils.readIntArrayFromFile(inputFile);
        } catch (FileNotFoundException e) {
            System.err.printf("Не удалось прочитать файл \"%s\"%n", inputFile);
            System.exit(2);
        } catch (NumberFormatException e) {
            System.err.printf("Файл \"%s\": в первой строке должны быть целые числа%n", inputFile);
            System.exit(3);
        }
        if (arr.length == 0) {
            System.err.printf("Файл \"%s\": массив пуст%n", inputFile);
            System.exit(3);
        }
        return arr;
    }
    
}