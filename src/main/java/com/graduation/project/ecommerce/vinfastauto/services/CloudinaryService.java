package com.graduation.project.ecommerce.vinfastauto.services;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public String uploadImage(MultipartFile file) throws IOException {
        Map<?, ?> params1 = ObjectUtils.asMap(
                "folder", "vinfastauto",
                "use_filename", true,
                "unique_filename", false,
                "overwrite", true,
                "resource_type", "auto");

        Map<?, ?> uploadResult = cloudinary.uploader().upload(file.getBytes(), params1);

        return uploadResult.get("secure_url").toString();
    }
}
