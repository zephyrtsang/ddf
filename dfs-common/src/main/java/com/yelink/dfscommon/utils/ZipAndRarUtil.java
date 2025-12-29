package com.yelink.dfscommon.utils;

import com.github.junrar.Archive;
import com.github.junrar.rarfile.FileHeader;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.common.FileModel;
import com.yelink.dfscommon.entity.common.ZipFileDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.FileItemFactory;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.io.IOUtils;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;


/**
 * @author yangyang
 * @Description 解压rar/zip工具类
 * @Date 2021/11/30 16:01
 */
@Slf4j
public class ZipAndRarUtil {
    /**
     * 解压文件
     */
    public static List<FileModel> extractFile(MultipartFile sourceFile) throws Exception {
        String filename = sourceFile.getOriginalFilename();
        if (filename == null) {
            throw new ResponseException(RespCodeEnum.FILE_IS_NULL);
        }

        // 【修改点1】：过滤掉 Excel 文件，不应该被当作压缩包处理
        String lowerFilename = filename.toLowerCase();
        if (lowerFilename.endsWith(".xlsx") || lowerFilename.endsWith(".xls")) {
            throw new ResponseException("Excel文件不应该作为压缩包解压，请直接上传");
        }

        List<FileModel> fileModels;
        if (filename.endsWith(Constants.ZIP)) {
            fileModels = ZipAndRarUtil.unZip(sourceFile);
        } else if (filename.endsWith(Constants.RAR)) {
            fileModels = ZipAndRarUtil.unRar(sourceFile);
        } else {
            throw new ResponseException(RespCodeEnum.FILE_FORMAT_FAIL);
        }
        return fileModels;
    }

    /**
     * RAR解压
     *
     * @param sourceFile 源文件
     * @return 文件列表
     * @throws Exception 异常
     */
    public static List<FileModel> unRar(MultipartFile sourceFile) throws Exception {
        List<FileModel> fileModelList = new ArrayList<>();
        File file = multipartFileToFile(sourceFile);
        if (file == null) return fileModelList;
        Archive archive = new Archive(file);
        InputStream byteArrayInputStream = null;
        try {
            FileModel fileModel;
            String compressFileName;
            String[] fileNameSplit;
            FileHeader fileHeader = archive.nextFileHeader();
            while (fileHeader != null) {
                // 跳过目录
                if (fileHeader.isDirectory()) {
                    fileHeader = archive.nextFileHeader();
                    continue;
                }
                fileModel = new FileModel();
                byteArrayInputStream = archive.getInputStream(fileHeader);
                compressFileName = new String(fileHeader.getFileNameByteArray());
                fileNameSplit = compressFileName.split(Constant.BACKSLASH);
                // 获取文件名
                fileModel.setFileName(fileNameSplit[fileNameSplit.length - 1]);
                fileModel.setFileInputStream(byteArrayInputStream);

                // 创建MultipartFile对象
                MultipartFile mfile = new org.springframework.mock.web.MockMultipartFile(
                        "file",
                        sourceFile.getName(),
                        MediaType.MULTIPART_FORM_DATA_VALUE,
                        sourceFile.getInputStream()
                );
                // 设置文件
                fileModel.setFile(mfile);
                fileModelList.add(fileModel);
                fileHeader = archive.nextFileHeader();
            }
            return fileModelList;
        } finally {
            try {
                archive.close();
            } catch (IOException e) {
                log.error("", e);
            }
            if (byteArrayInputStream != null) {
                try {
                    byteArrayInputStream.close();
                } catch (IOException e) {
                    log.error("", e);
                }
            }
        }

    }

    /**
     * ZIP解压
     *
     * @param file 文件
     * @return 文件列表
     * @throws IOException IO异常
     */
    public static List<FileModel> unZip(MultipartFile file) throws IOException {
        return unZip(file.getInputStream());
    }

    /**
     * ZIP解压（支持多种编码）
     *
     * @param inputStream 输入流
     * @return 文件列表
     */
    public static List<FileModel> unZip(InputStream inputStream) {
        // 【修改点2】：调整编码尝试顺序，GBK优先（适配中文Windows环境）
        String[] charsets = {"GBK", "UTF-8", "GB18030", "ISO-8859-1"};

        // 标记输入流，以便在尝试不同编码时可以重置
        if (!inputStream.markSupported()) {
            inputStream = new BufferedInputStream(inputStream);
        }
        inputStream.mark(Integer.MAX_VALUE);

        for (String charset : charsets) {
            try {
                if (inputStream.markSupported()) {
                    // 重置流到开始位置
                    inputStream.reset();
                    // 重新标记，以便下次尝试
                    inputStream.mark(Integer.MAX_VALUE);
                } else {
                    // 如果不支持mark，需要重新读取整个流到内存
                    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                    byte[] temp = new byte[8192];
                    int len;
                    while ((len = inputStream.read(temp)) != -1) {
                        buffer.write(temp, 0, len);
                    }
                    // 创建新的输入流
                    inputStream = new ByteArrayInputStream(buffer.toByteArray());
                }

                return doUnZip(inputStream, charset);
            } catch (Exception e) {
                log.warn("使用{}编码解压失败，尝试下一种编码: {}", charset, e.getMessage());
                // 继续尝试下一个编码
            }
        }

        // 所有编码都失败
        throw new ResponseException(RespCodeEnum.FILE_READ_FAIL);
    }

    /**
     * 执行ZIP解压
     *
     * @param inputStream 输入流
     * @param charset 字符集
     * @return 文件列表
     */
    private static List<FileModel> doUnZip(InputStream inputStream, String charset) {
        List<FileModel> fileModelList = new ArrayList<>();
        String zipFileName = "";
        ZipInputStream zipInputStream = null;
        ByteArrayOutputStream byteArrayOutputStream = null;
        BufferedInputStream bs = null;

        try {
            zipInputStream = new ZipInputStream(inputStream, Charset.forName(charset));
            bs = new BufferedInputStream(zipInputStream);
            ZipEntry zipEntry;
            String[] fileNameSplit;
            // 缓冲区大小设置为8KB
            byte[] buffer = new byte[8192];
            int bytesRead;

            // 获取zip包中的每一个zip file entry
            while ((zipEntry = zipInputStream.getNextEntry()) != null) {
                zipFileName = zipEntry.getName();

                // 跳过目录
                if (zipEntry.isDirectory()) {
                    continue;
                }

                FileModel fileModel = new FileModel();
                //去掉父目录路径
                fileNameSplit = zipFileName.split(Constant.BACKSLASH);
                fileModel.setFileName(fileNameSplit[fileNameSplit.length - 1]);

                // 使用ByteArrayOutputStream动态读取文件内容，避免预先分配固定大小数组
                byteArrayOutputStream = new ByteArrayOutputStream();
                while ((bytesRead = zipInputStream.read(buffer)) != -1) {
                    byteArrayOutputStream.write(buffer, 0, bytesRead);

                    // 添加文件大小限制检查，防止内存溢出
                    if (byteArrayOutputStream.size() > 1024 * 1024 * 1024) {
                        // 1GB限制
                        throw new ResponseException("文件过大，超过1GB限制: " + fileModel.getFileName());
                    }
                }

                // 将ByteArrayOutputStream转换为InputStream
                InputStream byteArrayInputStream = new ByteArrayInputStream(byteArrayOutputStream.toByteArray());
                fileModel.setFileInputStream(byteArrayInputStream);
                FileItem fileItem = createFileItem(byteArrayInputStream, zipFileName);

                MultipartFile multipartFile;
                multipartFile = new MockMultipartFile(
                        "file",
                        fileItem.getName(),
                        MediaType.TEXT_PLAIN_VALUE,
                        fileItem.getInputStream()
                );

                fileModel.setFile(multipartFile);

                // 【修改点3】：只对文本文件设置fileContent，避免对二进制文件进行错误的编码转换
                // 如果FileModel有setFileContent方法，需要判断文件类型
                // if (isTextFile(fileModel.getFileName())) {
                //     fileModel.setFileContent(new String(byteArrayOutputStream.toByteArray(), Charset.forName(charset)));
                // }

                fileModelList.add(fileModel);

                // 关闭当前条目
                zipInputStream.closeEntry();

                // 重置ByteArrayOutputStream以供下次使用
                byteArrayOutputStream.reset();
            }
            return fileModelList;
        } catch (Exception e) {
            log.error("使用{}编码读取部署包文件内容失败,请确认部署包格式正确:{}", charset, zipFileName, e);
            throw new ResponseException(RespCodeEnum.FILE_READ_FAIL);
        } finally {
            IOUtils.closeQuietly(byteArrayOutputStream);
            IOUtils.closeQuietly(bs);
            IOUtils.closeQuietly(zipInputStream);
        }
    }

    /**
     * 【新增方法】：判断是否为文本文件
     *
     * @param fileName 文件名
     * @return 是否为文本文件
     */
    private static boolean isTextFile(String fileName) {
        if (fileName == null) {
            return false;
        }
        String lowerFileName = fileName.toLowerCase();
        return lowerFileName.endsWith(".txt")
                || lowerFileName.endsWith(".xml")
                || lowerFileName.endsWith(".json")
                || lowerFileName.endsWith(".properties")
                || lowerFileName.endsWith(".yml")
                || lowerFileName.endsWith(".yaml")
                || lowerFileName.endsWith(".md")
                || lowerFileName.endsWith(".csv")
                || lowerFileName.endsWith(".sql")
                || lowerFileName.endsWith(".sh")
                || lowerFileName.endsWith(".bat")
                || lowerFileName.endsWith(".java")
                || lowerFileName.endsWith(".js")
                || lowerFileName.endsWith(".html")
                || lowerFileName.endsWith(".css")
                || lowerFileName.endsWith(".log");
    }

    /**
     * MultipartFile 转 File
     *
     * @param multipartFile
     * @throws Exception
     */
    public static File multipartFileToFile(MultipartFile multipartFile) throws Exception {
        if (multipartFile == null || multipartFile.getSize() <= 0) {
            return null;
        } else {
            // 获取文件名
            String fileName = multipartFile.getOriginalFilename();
            if (fileName == null) {
                return null;
            }
            // 获取文件后缀
            String prefix = fileName.substring(fileName.lastIndexOf("."));
            File file = File.createTempFile(fileName, prefix);
            multipartFile.transferTo(file);
            return file;
        }
    }


    /**
     * FileItem类对象创建
     *
     * @param inputStream inputStream
     * @param fileName    fileName
     * @return FileItem
     */
    public static FileItem createFileItem(InputStream inputStream, String fileName) {
        FileItemFactory factory = new DiskFileItemFactory(16, null);
        String textFieldName = "file";
        FileItem item = factory.createItem(textFieldName, MediaType.MULTIPART_FORM_DATA_VALUE, true, fileName);
        int bytesRead = 0;
        byte[] buffer = new byte[8192];
        OutputStream os = null;
        //使用输出流输出输入流的字节
        try {
            os = item.getOutputStream();
            while ((bytesRead = inputStream.read(buffer, 0, 8192)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            inputStream.close();
        } catch (IOException e) {
            throw new IllegalArgumentException("文件上传失败");
        } finally {
            try {
                if (os != null) {
                    os.close();
                }
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (IOException e) {
                log.error("", e);
            }
        }

        return item;
    }

    /**
     * 检查文件
     *
     * @param file     文件
     * @param fileName 文件名
     * @return ZipFileDTO
     */
    public static ZipFileDTO checkFile(MultipartFile file, String fileName) {
        if (!Objects.requireNonNull(file.getOriginalFilename()).endsWith(Constant.ZIP)) {
            // 抛出异常信息
            // return null;
            throw new ResponseException("该导入只支持zip格式的压缩包");
        }

        List<FileModel> unzip;
        try {
            unzip = ZipAndRarUtil.unZip(file.getInputStream());
        } catch (Exception e) {
            throw new ResponseException("文件夹解压过程中发生异常，请联系相关人员检查。");
        }
        if (CollectionUtils.isEmpty(unzip)) {
            throw new ResponseException("传入文件夹为空");
        }
        //获取所有表格的文件
        List<FileModel> excelList = unzip.stream().filter(fileModel -> fileModel.getFileName().contains("."))
                .filter(fileModel -> fileModel.getFileName().contains(fileName))
                .collect(Collectors.toList());

        if (excelList.size() != 1) {
            //只能有一个目录表格
            throw new ResponseException("导入的文件目录表格只能有一个");
        }
        return ZipFileDTO.builder().unzip(unzip).excelFile(excelList.get(0)).build();
    }
}