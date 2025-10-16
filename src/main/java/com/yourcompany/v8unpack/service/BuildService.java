package com.yourcompany.v8unpack.service;

import com.yourcompany.v8unpack.model.*;
import com.yourcompany.v8unpack.util.FileUtils;
import com.yourcompany.v8unpack.util.MemoryUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * Сервис для сборки файлов 1С:Предприятия
 * 
 * Этот сервис отвечает за сборку объектной модели в файл 1С.
 */
public class BuildService {
    
    private DeflateService deflateService;
    
    /**
     * Конструктор по умолчанию
     */
    public BuildService() {
        this.deflateService = new DeflateService();
    }
    
    /**
     * Собрать объектную модель в файл 1С
     * @param v8File объектная модель файла 1С
     * @param filePath путь к файлу 1С для сохранения
     * @throws IOException если произошла ошибка ввода-вывода
     */
    public void build(V8File v8File, String filePath) throws IOException {
        byte[] data = build(v8File);
        FileUtils.writeByteArrayToFile(filePath, data);
    }
    
    /**
     * Собрать объектную модель в массив байтов
     * @param v8File объектная модель файла 1С
     * @return массив байтов файла 1С
     * @throws IOException если произошла ошибка ввода-вывода
     */
    public byte[] build(V8File v8File) throws IOException {
        if (v8File == null) {
            throw new IOException("Объект V8File не может быть null");
        }
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        
        try {
            // Собираем заголовок файла
            buildFileHeader(v8File, outputStream);
            
            // Собираем адреса элементов
            buildElementAddresses(v8File, outputStream);
            
            // Собираем элементы
            buildElements(v8File, outputStream);
            
            return outputStream.toByteArray();
        } finally {
            outputStream.close();
        }
    }
    
    /**
     * Собрать заголовок файла
     * @param v8File объектная модель файла 1С
     * @param outputStream поток для записи данных
     * @throws IOException если произошла ошибка ввода-вывода
     */
    private void buildFileHeader(V8File v8File, ByteArrayOutputStream outputStream) throws IOException {
        FileHeader header = v8File.getHeader();
        if (header == null) {
            header = new FileHeader();
        }
        
        // Записываем поля заголовка
        outputStream.write(MemoryUtils.intToByteArray(header.getNextPageAddr()));
        outputStream.write(MemoryUtils.intToByteArray(header.getPageSize()));
        outputStream.write(MemoryUtils.intToByteArray(header.getStorageVersion()));
        outputStream.write(MemoryUtils.intToByteArray(header.getReserved()));
    }
    
    /**
     * Собрать адреса элементов
     * @param v8File объектная модель файла 1С
     * @param outputStream поток для записи данных
     * @throws IOException если произошла ошибка ввода-вывода
     */
    private void buildElementAddresses(V8File v8File, ByteArrayOutputStream outputStream) throws IOException {
        List<ElementAddress> elemAddrs = v8File.getElemsAddrs();
        
        // Создаем заголовок блока адресов
        BlockHeader blockHeader = new BlockHeader();
        blockHeader.setDataSize(elemAddrs.size() * ElementAddress.getSize());
        blockHeader.setPageSize(FileHeader.DEFAULT_PAGE_SIZE);
        blockHeader.setNextPageAddr(FileHeader.FF_SIGNATURE);
        
        // Записываем заголовок блока
        writeBlockHeader(blockHeader, outputStream);
        
        // Записываем адреса элементов
        for (ElementAddress addr : elemAddrs) {
            outputStream.write(MemoryUtils.intToByteArray(addr.getElemHeaderAddr()));
            outputStream.write(MemoryUtils.intToByteArray(addr.getElemDataAddr()));
            outputStream.write(MemoryUtils.intToByteArray(addr.getFfSignature()));
        }
        
        // Дополняем нулями до размера страницы
        int dataSize = elemAddrs.size() * ElementAddress.getSize();
        int padding = FileHeader.DEFAULT_PAGE_SIZE - (BlockHeader.getSize() + dataSize) % FileHeader.DEFAULT_PAGE_SIZE;
        if (padding > 0 && padding < FileHeader.DEFAULT_PAGE_SIZE) {
            for (int i = 0; i < padding; i++) {
                outputStream.write(0);
            }
        }
    }
    
    /**
     * Собрать элементы файла
     * @param v8File объектная модель файла 1С
     * @param outputStream поток для записи данных
     * @throws IOException если произошла ошибка ввода-вывода
     */
    private void buildElements(V8File v8File, ByteArrayOutputStream outputStream) throws IOException {
        List<V8Element> elements = v8File.getElements();
        
        for (V8Element element : elements) {
            // Собираем заголовок элемента
            buildElementHeader(element, outputStream);
            
            // Собираем данные элемента
            buildElementData(element, outputStream);
        }
    }
    
    /**
     * Собрать заголовок элемента
     * @param element элемент файла
     * @param outputStream поток для записи данных
     * @throws IOException если произошла ошибка ввода-вывода
     */
    private void buildElementHeader(V8Element element, ByteArrayOutputStream outputStream) throws IOException {
        byte[] header = element.getHeader();
        if (header == null) {
            header = new byte[0];
        }
        
        // Создаем заголовок блока
        BlockHeader blockHeader = new BlockHeader();
        blockHeader.setDataSize(header.length);
        blockHeader.setPageSize(header.length > 0 ? ((header.length / FileHeader.DEFAULT_PAGE_SIZE) + 1) * FileHeader.DEFAULT_PAGE_SIZE : FileHeader.DEFAULT_PAGE_SIZE);
        blockHeader.setNextPageAddr(FileHeader.FF_SIGNATURE);
        
        // Записываем заголовок блока
        writeBlockHeader(blockHeader, outputStream);
        
        // Записываем данные заголовка элемента
        outputStream.write(header);
        
        // Дополняем нулями до размера страницы
        int padding = blockHeader.getPageSize() - header.length;
        if (padding > 0) {
            for (int i = 0; i < padding; i++) {
                outputStream.write(0);
            }
        }
    }
    
    /**
     * Собрать данные элемента
     * @param element элемент файла
     * @param outputStream поток для записи данных
     * @throws IOException если произошла ошибка ввода-вывода
     */
    private void buildElementData(V8Element element, ByteArrayOutputStream outputStream) throws IOException {
        byte[] data = element.getData();
        if (data == null) {
            data = new byte[0];
        }
        
        // Создаем заголовок блока
        BlockHeader blockHeader = new BlockHeader();
        blockHeader.setDataSize(data.length);
        blockHeader.setPageSize(data.length > 0 ? ((data.length / FileHeader.DEFAULT_PAGE_SIZE) + 1) * FileHeader.DEFAULT_PAGE_SIZE : FileHeader.DEFAULT_PAGE_SIZE);
        blockHeader.setNextPageAddr(FileHeader.FF_SIGNATURE);
        
        // Записываем заголовок блока
        writeBlockHeader(blockHeader, outputStream);
        
        // Записываем данные элемента
        outputStream.write(data);
        
        // Дополняем нулями до размера страницы
        int padding = blockHeader.getPageSize() - data.length;
        if (padding > 0) {
            for (int i = 0; i < padding; i++) {
                outputStream.write(0);
            }
        }
    }
    
    /**
     * Записать заголовок блока в поток
     * @param blockHeader заголовок блока
     * @param outputStream поток для записи данных
     * @throws IOException если произошла ошибка ввода-вывода
     */
    private void writeBlockHeader(BlockHeader blockHeader, ByteArrayOutputStream outputStream) throws IOException {
        // Записываем символы окончания строк и данные заголовка
        outputStream.write((byte) blockHeader.getEol0D());
        outputStream.write((byte) blockHeader.getEol0A());
        outputStream.write(blockHeader.getDataSizeHex().getBytes());
        outputStream.write((byte) blockHeader.getSpace1());
        outputStream.write(blockHeader.getPageSizeHex().getBytes());
        outputStream.write((byte) blockHeader.getSpace2());
        outputStream.write(blockHeader.getNextPageAddrHex().getBytes());
        outputStream.write((byte) blockHeader.getSpace3());
        outputStream.write((byte) blockHeader.getEol20D());
        outputStream.write((byte) blockHeader.getEol20A());
    }
}