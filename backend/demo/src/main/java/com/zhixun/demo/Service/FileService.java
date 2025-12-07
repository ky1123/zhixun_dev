package com.zhixun.demo.Service;

import org.springframework.web.multipart.MultipartFile;

public interface FileService {
    /**
     * 上传文件
     * @param file 上传的文件
     * @return 文件访问URL
     */
    String uploadFile(MultipartFile file);

    /**
     * 删除文件
     * @param fileUrl 文件URL
     */
    void deleteFile(String fileUrl);

    /**
     * 验证文件类型
     * @param file 文件
     * @return 是否为允许的图片类型
     */
    boolean isValidImageFile(MultipartFile file);
}
