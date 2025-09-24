/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform;

import net.coobird.thumbnailator.Thumbnails;
import net.coobird.thumbnailator.geometry.Positions;

import java.io.File;
import java.io.IOException;

/**
 * class for imagethumbnail functionality
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
public class ImageThumbnail {

    public static void main(String[] args) {
        File sourceImageFile = new File("D:\\tmp\\hue1.png");
        File destinationImageFile = new File("D:\\tmp\\hue.png");

        try {
            Thumbnails.of(sourceImageFile)
                    .size(360, 260)
                    .keepAspectRatio(true)
                    .crop(Positions.BOTTOM_LEFT)
                    .toFile(destinationImageFile);

            System.out.println("Thumbnail created successfully!");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
