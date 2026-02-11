package com.mygroup.invoicemanagementsystem.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class LoadResultDTO {

    private int totalProcessed;
    private int loaded;
    private int duplicatesSkipped;
    private int inconsistentCount;
}