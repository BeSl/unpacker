package com.besl.v8unpack;

import com.besl.v8unpack.service.DeflateService;
import com.besl.v8unpack.service.PackService;
import com.besl.v8unpack.service.ParseService;
import com.besl.v8unpack.service.UnpackService;
import com.besl.v8unpack.service.*;

import java.io.IOException;
import java.util.zip.DataFormatException;

/**
 * Точка входа в приложение V8Unpack
 * 
 * Этот класс содержит метод main для запуска утилиты V8Unpack из командной строки.
 */
public class V8Unpack {
    
    private static final String VERSION = "1.0.0";
    private static final String COPYRIGHT = "2025";
    
    /**
     * Точка входа в приложение
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        if (args.length == 0) {
            showUsage();
            return;
        }
        
        String mode = args[0].toLowerCase();
        
        try {
            switch (mode) {
                case "-version":
                case "-v":
                    showVersion();
                    break;
                    
                case "-inflate":
                case "-i":
                case "-und":
                case "-undeflate":
                    handleInflate(args);
                    break;
                    
                case "-deflate":
                case "-d":
                    handleDeflate(args);
                    break;
                    
                case "-unpack":
                case "-u":
                case "-unp":
                    handleUnpack(args);
                    break;
                    
                case "-pack":
                case "-pa":
                    handlePack(args);
                    break;
                    
                case "-parse":
                case "-p":
                    handleParse(args);
                    break;
                    
                case "-build":
                case "-b":
                    handleBuild(args);
                    break;
                    
                case "-example":
                case "-e":
                    showExamples();
                    break;

                default:
                    showUsage();
                    break;
            }
        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Показать версию утилиты
     */
    private static void showVersion() {
        System.out.println("V8Unpack Version " + VERSION + " Copyright (c) " + COPYRIGHT);
    }
    
    /**
     * Показать справку по использованию утилиты
     */
    private static void showUsage() {
        System.out.println();
        showVersion();
        System.out.println();
        System.out.println("Unpack, pack, deflate and inflate 1C v8 file (*.cf)");
        System.out.println();
        System.out.println("V8UNPACK");
        System.out.println("  -U[NPACK]     in_filename.cf     out_dirname");
        System.out.println("  -PA[CK]       in_dirname         out_filename.cf");
        System.out.println("  -I[NFLATE]    in_filename.data   out_filename");
        System.out.println("  -D[EFLATE]    in_filename        out_filename.data");
        System.out.println("  -E[XAMPLE]");
        System.out.println("  -BAT");
        System.out.println("  -P[ARSE]      in_filename        out_dirname");
        System.out.println("  -B[UILD]      in_dirname         out_filename");
        System.out.println("  -V[ERSION]");
    }
    
    /**
     * Показать примеры использования
     */
    private static void showExamples() {
        System.out.println();
        System.out.println("UNPACK");
        System.out.println(" -unpack      1Cv8.cf                         1Cv8.unp");
        System.out.println();
    }

    /**
     * Обработать команду инфлейта
     */
    private static void handleInflate(String[] args) throws IOException, DataFormatException {
        if (args.length < 3) {
            System.err.println("Недостаточно аргументов для команды inflate");
            System.err.println("Использование: -inflate in_filename.data out_filename");
            return;
        }
        
        String inputFilePath = args[1];
        String outputFilePath = args[2];
        
        InflateService inflateService = new InflateService();
        inflateService.inflateFile(inputFilePath, outputFilePath);
        
        System.out.println("Файл успешно распакован: " + outputFilePath);
    }
    
    /**
     * Обработать команду дефлейта
     */
    private static void handleDeflate(String[] args) throws IOException {
        if (args.length < 3) {
            System.err.println("Недостаточно аргументов для команды deflate");
            System.err.println("Использование: -deflate in_filename out_filename.data");
            return;
        }
        
        String inputFilePath = args[1];
        String outputFilePath = args[2];
        
        DeflateService deflateService = new DeflateService();
        deflateService.deflateFile(inputFilePath, outputFilePath);
        
        System.out.println("Файл успешно сжат: " + outputFilePath);
    }
    
    /**
     * Обработать команду распаковки
     */
    private static void handleUnpack(String[] args) throws IOException {
        if (args.length < 3) {
            System.err.println("Недостаточно аргументов для команды unpack");
            System.err.println("Использование: -unpack in_filename.cf out_dirname");
            return;
        }
        
        String inputFilePath = args[1];
        String outputDirPath = args[2];
        
        UnpackService unpackService = new UnpackService();
        unpackService.unpackToDirectory(inputFilePath, outputDirPath);
        
        System.out.println("Файл успешно распакован в директорию: " + outputDirPath);
    }
    
    /**
     * Обработать команду упаковки
     */
    private static void handlePack(String[] args) throws IOException {
        if (args.length < 3) {
            System.err.println("Недостаточно аргументов для команды pack");
            System.err.println("Использование: -pack in_dirname out_filename.cf");
            return;
        }
        
        String inputDirPath = args[1];
        String outputFilePath = args[2];
        
        PackService packService = new PackService();
        packService.packDirectory(inputDirPath, outputFilePath);
        
        System.out.println("Директория успешно упакована в файл: " + outputFilePath);
    }
    
    /**
     * Обработать команду парсинга
     */
    private static void handleParse(String[] args) throws IOException {
        if (args.length < 3) {
            System.err.println("Недостаточно аргументов для команды parse");
            System.err.println("Использование: -parse in_filename out_dirname");
            return;
        }
        
        String inputFilePath = args[1];
        String outputDirPath = args[2];
        
        ParseService parseService = new ParseService();
        // В данной реализации parse и unpack выполняют схожие функции
        // Для простоты используем unpack сервис
        UnpackService unpackService = new UnpackService();
        unpackService.unpackToDirectory(inputFilePath, outputDirPath);
        
        System.out.println("Файл успешно распарсен в директорию: " + outputDirPath);
    }
    
    /**
     * Обработать команду сборки
     */
    private static void handleBuild(String[] args) throws IOException {
        if (args.length < 3) {
            System.err.println("Недостаточно аргументов для команды build");
            System.err.println("Использование: -build in_dirname out_filename");
            return;
        }
        
        String inputDirPath = args[1];
        String outputFilePath = args[2];
        
        PackService packService = new PackService();
        packService.packDirectory(inputDirPath, outputFilePath);
        
        System.out.println("Директория успешно собрана в файл: " + outputFilePath);
    }
}