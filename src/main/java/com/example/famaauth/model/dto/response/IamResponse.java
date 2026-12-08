package com.example.famaauth.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IamResponse<P> implements Serializable {
    private String message;
    private P payload;
    private boolean success;

    public static <P> IamResponse<P> success(P payload) {
        return new IamResponse<P>("success", payload, true);
    }

}
