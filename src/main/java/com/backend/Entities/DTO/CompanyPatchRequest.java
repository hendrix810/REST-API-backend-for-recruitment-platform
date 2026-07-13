package com.backend.Entities.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
public class CompanyPatchRequest {
    public String companyName;
    public String description;
    public String website;
    public String address;
    public String scale;
    public String taxCode;

    private boolean isCompanyNameProvided = false;
    private boolean isDescriptionProvided = false;
    private boolean isWebsiteProvided = false;
    private boolean isAddressProvided = false;
    private boolean isScaleProvided = false;
    private boolean isTaxCodeProvided = false;

    public void setCompany_name(Object companyName) {
        if (companyName==null) this.companyName = null;
        else this.companyName = companyName.toString();
        this.isCompanyNameProvided = true;
    }

    public void setDescription(Object description) {
        if (description==null) this.description = null;
        else this.description = description.toString();
        this.isDescriptionProvided = true;
    }

    public void setWebsite(Object website) {
        if (website==null) this.website = null;
        else this.website = website.toString();
        this.isWebsiteProvided = true;
    }

    public void setAddress(Object address) {
        if (address==null) this.address = null;
        else this.address = address.toString();
        this.isAddressProvided = true;
    }

    public void setScale(Object scale) {
        if (scale==null) this.scale = null;
        else this.scale = scale.toString();
        this.isScaleProvided = true;
    }

    public void setTaxCode(Object taxCode) {
        if (taxCode==null) this.taxCode = null;
        else this.taxCode = taxCode.toString();
        this.isTaxCodeProvided = true;
    }
}
