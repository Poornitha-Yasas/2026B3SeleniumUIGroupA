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

    private String registerEmail;
    private String registerPassword;
    private String displayName;
    private String registeringAs;
    private String bornCity;
    private String bornCountry;
    private String detailsBio;
    private String verificationEmail;
    private String verificationCode;
    private String verificationButton;

    private String createAccountButton;
    private String bothCreateAccountButton;
    private boolean selectTermsCheckbox;
    private boolean clickAgreeButton;

    private String bothRegisterEmail;
    private String bothRegisterPassword;
    private String bothDisplayName;
    private String bothRole;
    private String bothSpecialCategory;
    private String bothSubCategory;
    private String bothExperiencedYears;
    private String bothHourlyRate;
    private String bothPrimaryWorkArea;
    private String bothPreferredArea;
    private String bothRateCurrency;
    private String bothServiceRadius;
    private boolean bothServiceLocationPin;
    private boolean bothUseMyLocation;
    private boolean bothClearPin;
    private String bothCity;
    private String bothCountry;
    private String bothBio;

}
