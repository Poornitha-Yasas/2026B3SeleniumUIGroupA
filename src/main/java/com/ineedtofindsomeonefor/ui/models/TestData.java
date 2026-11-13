package com.ineedtofindsomeonefor.ui.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class TestData {

    private String tcId;
    private String loginEmail;
    private String loginPassword;
    private String greetingText;

}
