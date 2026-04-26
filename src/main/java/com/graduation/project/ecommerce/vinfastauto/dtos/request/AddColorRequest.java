package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddColorRequest {
    private String colorCode;
    private String colorName;
    private String colorHex;
    private String colorHex2;
}
