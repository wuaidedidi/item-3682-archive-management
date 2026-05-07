package com.archive.service;

import com.archive.common.PageResult;
import com.archive.common.Result;
import com.archive.dto.ArchiveRequest;
import com.archive.entity.Archive;
import com.archive.entity.BorrowRecord;
import com.archive.mapper.ArchiveMapper;
import com.archive.mapper.BorrowRecordMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class ArchiveService {

    private static final Logger logger = LoggerFactory.getLogger(ArchiveService.class);
    private static final String UPLOAD_DIR = "/app/uploads/";

    private final ArchiveMapper archiveMapper;
    private final BorrowRecordMapper borrowRecordMapper;

    public ArchiveService(ArchiveMapper archiveMapper, BorrowRecordMapper borrowRecordMapper) {
        this.archiveMapper = archiveMapper;
        this.borrowRecordMapper = borrowRecordMapper;
    }

    public Result<PageResult<Archive>> list(int page, int size, String title, Long categoryId,
                                            String securityLevel, Integer status) {
        Page<Archive> pageParam = new Page<>(page, size);
        var result = archiveMapper.selectArchivePage(pageParam, title, categoryId, securityLevel, status);

        PageResult<Archive> pageResult = new PageResult<>(
                result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize()
        );
        return Result.success(pageResult);
    }

    public Result<Archive> getById(Long id) {
        Archive archive = archiveMapper.selectById(id);
        if (archive == null) {
            return Result.error("档案不存在");
        }
        return Result.success(archive);
    }

    public Result<Void> create(ArchiveRequest request, MultipartFile file, Long creatorId) {
        Archive archive = new Archive();
        archive.setArchiveNo(generateArchiveNo());
        archive.setTitle(request.getTitle());
        archive.setCategoryId(request.getCategoryId());
        archive.setDescription(request.getDescription());
        archive.setSecurityLevel(request.getSecurityLevel() != null ? request.getSecurityLevel() : "普通");
        archive.setStatus(1);
        archive.setCreatorId(creatorId);
        archive.setDeleted(0);

        if (file != null && !file.isEmpty()) {
            try {
                String savedPath = saveFile(file);
                archive.setFileUrl(savedPath);
                archive.setFileName(file.getOriginalFilename());
                archive.setFileSize(file.getSize());
                archive.setFileType(getFileExtension(file.getOriginalFilename()));
            } catch (IOException e) {
                logger.error("文件上传失败", e);
                return Result.error("文件上传失败");
            }
        }

        archiveMapper.insert(archive);
        logger.info("创建档案: {} - {}", archive.getArchiveNo(), archive.getTitle());
        return Result.success("创建成功", null);
    }

    public Result<Void> update(Long id, ArchiveRequest request, MultipartFile file) {
        Archive archive = archiveMapper.selectById(id);
        if (archive == null) {
            return Result.error("档案不存在");
        }

        archive.setTitle(request.getTitle());
        archive.setCategoryId(request.getCategoryId());
        archive.setDescription(request.getDescription());
        if (request.getSecurityLevel() != null) {
            archive.setSecurityLevel(request.getSecurityLevel());
        }

        if (file != null && !file.isEmpty()) {
            try {
                String savedPath = saveFile(file);
                archive.setFileUrl(savedPath);
                archive.setFileName(file.getOriginalFilename());
                archive.setFileSize(file.getSize());
                archive.setFileType(getFileExtension(file.getOriginalFilename()));
            } catch (IOException e) {
                logger.error("文件上传失败", e);
                return Result.error("文件上传失败");
            }
        }

        archiveMapper.updateById(archive);
        logger.info("更新档案: {} - {}", archive.getArchiveNo(), archive.getTitle());
        return Result.success("更新成功", null);
    }

    public Result<Void> delete(Long id) {
        Archive archive = archiveMapper.selectById(id);
        if (archive == null) {
            return Result.error("档案不存在");
        }

        LambdaQueryWrapper<BorrowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BorrowRecord::getArchiveId, id).in(BorrowRecord::getStatus, 0, 1);
        long borrowCount = borrowRecordMapper.selectCount(wrapper);
        if (borrowCount > 0) {
            return Result.error("该档案有未完成的借阅记录，无法删除");
        }

        archiveMapper.deleteById(id);
        logger.info("删除档案: {}", archive.getTitle());
        return Result.success("删除成功", null);
    }

    public Result<Void> updateStatus(Long id, Integer status) {
        Archive archive = archiveMapper.selectById(id);
        if (archive == null) {
            return Result.error("档案不存在");
        }
        archive.setStatus(status);
        archiveMapper.updateById(archive);
        logger.info("档案 {} 状态更新为 {}", archive.getTitle(), status == 1 ? "启用" : "禁用");
        return Result.success("状态更新成功", null);
    }

    private String generateArchiveNo() {
        String prefix = "DA";
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String random = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return prefix + dateStr + random;
    }

    private String saveFile(MultipartFile file) throws IOException {
        String dateDir = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String dir = UPLOAD_DIR + dateDir;
        File dirFile = new File(dir);
        if (!dirFile.exists()) {
            dirFile.mkdirs();
        }

        String ext = getFileExtension(file.getOriginalFilename());
        String newFileName = UUID.randomUUID().toString() + (ext.isEmpty() ? "" : "." + ext);
        String fullPath = dir + "/" + newFileName;

        file.transferTo(new File(fullPath));
        return "/uploads/" + dateDir + "/" + newFileName;
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }
}
