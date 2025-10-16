package com.yourcompany.v8unpack.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Утилиты для работы с файлами
 * 
 * Этот класс содержит вспомогательные методы для работы с файлами,
 * такие как чтение, запись и другие операции.
 */
public class FileUtils {
    
    /**
     * Прочитать файл в массив байтов
     * @param filePath путь к файлу для чтения
     * @return массив байтов файла
     * @throws IOException если произошла ошибка ввода-вывода
     */
    public static byte[] readFileToByteArray(String filePath) throws IOException {
        if (filePath == null || filePath.isEmpty()) {
            throw new IOException("Путь к файлу не может быть пустым");
        }
        
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            throw new IOException("Файл не существует: " + filePath);
        }
        
        return Files.readAllBytes(path);
    }
    
    /**
     * Записать массив байтов в файл
     * @param filePath путь к файлу для записи
     * @param data массив байтов для записи
     * @throws IOException если произошла ошибка ввода-вывода
     */
    public static void writeByteArrayToFile(String filePath, byte[] data) throws IOException {
        if (filePath == null || filePath.isEmpty()) {
            throw new IOException("Путь к файлу не может быть пустым");
        }
        
        if (data == null) {
            data = new byte[0];
        }
        
        Path path = Paths.get(filePath);
        Path parent = path.getParent();
        
        // Создаем директории, если они не существуют
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
        
        Files.write(path, data);
    }
    
    /**
     * Проверить, существует ли файл
     * @param filePath путь к файлу для проверки
     * @return true, если файл существует, иначе false
     */
    public static boolean fileExists(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return false;
        }
        
        return Files.exists(Paths.get(filePath));
    }
    
    /**
     * Проверить, существует ли директория
     * @param dirPath путь к директории для проверки
     * @return true, если директория существует, иначе false
     */
    public static boolean directoryExists(String dirPath) {
        if (dirPath == null || dirPath.isEmpty()) {
            return false;
        }
        
        return Files.exists(Paths.get(dirPath)) && Files.isDirectory(Paths.get(dirPath));
    }
    
    /**
     * Создать директорию
     * @param dirPath путь к директории для создания
     * @throws IOException если произошла ошибка ввода-вывода
     */
    public static void createDirectory(String dirPath) throws IOException {
        if (dirPath == null || dirPath.isEmpty()) {
            throw new IOException("Путь к директории не может быть пустым");
        }
        
        Path path = Paths.get(dirPath);
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }
    }
    
    /**
     * Получить размер файла
     * @param filePath путь к файлу
     * @return размер файла в байтах
     * @throws IOException если произошла ошибка ввода-вывода
     */
    public static long getFileSize(String filePath) throws IOException {
        if (filePath == null || filePath.isEmpty()) {
            throw new IOException("Путь к файлу не может быть пустым");
        }
        
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            throw new IOException("Файл не существует: " + filePath);
        }
        
        return Files.size(path);
    }
    
    /**
     * Удалить файл
     * @param filePath путь к файлу для удаления
     * @throws IOException если произошла ошибка ввода-вывода
     */
    public static void deleteFile(String filePath) throws IOException {
        if (filePath == null || filePath.isEmpty()) {
            throw new IOException("Путь к файлу не может быть пустым");
        }
        
        Path path = Paths.get(filePath);
        if (Files.exists(path)) {
            Files.delete(path);
        }
    }
    
    /**
     * Получить имя файла без пути
     * @param filePath путь к файлу
     * @return имя файла
     */
    public static String getFileName(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return "";
        }
        
        Path path = Paths.get(filePath);
        return path.getFileName().toString();
    }
    
    /**
     * Получить расширение файла
     * @param filePath путь к файлу
     * @return расширение файла
     */
    public static String getFileExtension(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return "";
        }
        
        String fileName = getFileName(filePath);
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0 && dotIndex < fileName.length() - 1) {
            return fileName.substring(dotIndex + 1);
        }
        
        return "";
    }
}