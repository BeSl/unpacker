package com.yourcompany.v8unpack.service;

import com.yourcompany.v8unpack.model.*;
import com.yourcompany.v8unpack.util.FileUtils;
import com.yourcompany.v8unpack.util.MemoryUtils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Сервис для упаковки файлов 1С:Предприятия
 * 
 * Этот сервис отвечает за упаковку отдельных компонентов в файл 1С (.cf, .epf, .erf и др.).
 */
public class PackService {
    
    private DeflateService deflateService;
    private BuildService buildService;
    
    /**
     * Конструктор по умолчанию
     */
    public PackService() {
        this.deflateService = new DeflateService();
        this.buildService = new BuildService();
    }
    
    /**
     * Упаковать объект V8File в файл 1С
     * @param v8File объект V8File для упаковки
     * @param filePath путь к файлу 1С для сохранения
     * @throws IOException если произошла ошибка ввода-вывода
     */
    public void pack(V8File v8File, String filePath) throws IOException {
        byte[] data = pack(v8File);
        FileUtils.writeByteArrayToFile(filePath, data);
    }
    
    /**
     * Упаковать объект V8File в массив байтов
     * @param v8File объект V8File для упаковки
     * @return массив байтов файла 1С
     * @throws IOException если произошла ошибка ввода-вывода
     */
    public byte[] pack(V8File v8File) throws IOException {
        if (v8File == null) {
            throw new IOException("Объект V8File не может быть null");
        }
        
        // Сжимаем данные элементов
        packElements(v8File);
        
        // Собираем файл
        return buildService.build(v8File);
    }
    
    /**
     * Сжать данные элементов
     * @param v8File объект V8File
     * @throws IOException если произошла ошибка ввода-вывода
     */
    private void packElements(V8File v8File) throws IOException {
        for (V8Element element : v8File.getElements()) {
            if (element.isV8File()) {
                // Рекурсивно упаковываем вложенный файл
                byte[] nestedData = pack(element.getUnpackedData());
                byte[] compressedData = deflateService.deflate(nestedData);
                element.setData(compressedData);
            } else {
                // Сжимаем данные элемента
                byte[] data = element.getData();
                if (data != null && data.length > 0) {
                    byte[] compressedData = deflateService.deflate(data);
                    element.setData(compressedData);
                }
            }
        }
    }
    
    /**
     * Упаковать директорию в файл 1С
     * @param inputDirPath путь к директории для упаковки
     * @param outputFilePath путь к файлу 1С для сохранения
     * @throws IOException если произошла ошибка ввода-вывода
     */
    public void packDirectory(String inputDirPath, String outputFilePath) throws IOException {
        // Создаем объект V8File из директории
        V8File v8File = createV8FileFromDirectory(inputDirPath);
        
        // Упаковываем в файл
        pack(v8File, outputFilePath);
    }
    
    /**
     * Создать объект V8File из директории
     * @param dirPath путь к директории
     * @return объект V8File
     * @throws IOException если произошла ошибка ввода-вывода
     */
    private V8File createV8FileFromDirectory(String dirPath) throws IOException {
        V8File v8File = new V8File();
        
        // Устанавливаем заголовок файла по умолчанию
        FileHeader header = new FileHeader();
        header.setNextPageAddr(FileHeader.FF_SIGNATURE);
        header.setPageSize(FileHeader.DEFAULT_PAGE_SIZE);
        header.setStorageVersion(0);
        header.setReserved(0);
        v8File.setHeader(header);
        
        // Читаем элементы из директории
        List<V8Element> elements = readElementsFromDirectory(dirPath);
        v8File.setElements(elements);
        
        // Создаем адреса элементов
        List<ElementAddress> elemAddrs = createElementAddresses(elements);
        v8File.setElemsAddrs(elemAddrs);
        
        return v8File;
    }
    
    /**
     * Прочитать элементы из директории
     * @param dirPath путь к директории
     * @return список элементов
     * @throws IOException если произошла ошибка ввода-вывода
     */
    private List<V8Element> readElementsFromDirectory(String dirPath) throws IOException {
        List<V8Element> elements = new ArrayList<>();
        
        Path dir = Paths.get(dirPath);
        if (!Files.exists(dir) || !Files.isDirectory(dir)) {
            throw new IOException("Директория не существует: " + dirPath);
        }
        
        File[] files = dir.toFile().listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isHidden()) {
                    continue;
                }
                
                V8Element element = new V8Element();
                
                // Устанавливаем имя элемента
                element.setElementName(file.getName());
                
                if (file.isDirectory()) {
                    // Рекурсивно читаем вложенную директорию
                    element.setV8File(true);
                    V8File nestedFile = createV8FileFromDirectory(file.getAbsolutePath());
                    element.setUnpackedData(nestedFile);
                } else {
                    // Читаем данные файла
                    element.setV8File(false);
                    byte[] data = Files.readAllBytes(file.toPath());
                    element.setData(data);
                }
                
                elements.add(element);
            }
        }
        
        return elements;
    }
    
    /**
     * Создать адреса элементов
     * @param elements список элементов
     * @return список адресов элементов
     */
    private List<ElementAddress> createElementAddresses(List<V8Element> elements) {
        List<ElementAddress> elemAddrs = new ArrayList<>();
        
        // Вычисляем начальный адрес для адресов элементов
        int currentAddr = FileHeader.getSize() + BlockHeader.getSize();
        
        // Добавляем размер блока адресов (минимум одна страница)
        int addrBlockSize = Math.max(elements.size() * ElementAddress.getSize(), FileHeader.DEFAULT_PAGE_SIZE);
        currentAddr += addrBlockSize;
        
        for (V8Element element : elements) {
            ElementAddress addr = new ElementAddress();
            
            // Адрес заголовка элемента
            addr.setElemHeaderAddr(currentAddr);
            
            // Вычисляем размер заголовка элемента
            int headerSize = element.getHeaderSize();
            int headerPageSize = ((headerSize / FileHeader.DEFAULT_PAGE_SIZE) + 1) * FileHeader.DEFAULT_PAGE_SIZE;
            
            // Адрес данных элемента
            addr.setElemDataAddr(currentAddr + BlockHeader.getSize() + headerPageSize);
            
            // Сигнатура
            addr.setFfSignature(FileHeader.FF_SIGNATURE);
            
            elemAddrs.add(addr);
            
            // Обновляем текущий адрес
            int dataSize = element.getDataSize();
            int dataPageSize = ((dataSize / FileHeader.DEFAULT_PAGE_SIZE) + 1) * FileHeader.DEFAULT_PAGE_SIZE;
            currentAddr += BlockHeader.getSize() + headerPageSize + BlockHeader.getSize() + dataPageSize;
        }
        
        return elemAddrs;
    }
}