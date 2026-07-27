package com.backend.Entities.DTO.JobController;

import com.backend.Enums.JobType;
import com.backend.Exceptions.BadRequest;
import com.backend.Exceptions.BusinessException;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.web.firewall.RequestRejectedException;
import org.springframework.web.bind.annotation.RequestParam;

@Getter
@Setter
public class GetJobsRequest {
    private String keyword;
    private Integer category_id;
    private String location;
    private JobType job_type;
    private Integer salary_min;
    private Integer page;
    private Integer limit;

    private boolean keywordProvided;
    private boolean category_idProvided;
    private boolean locationProvided;
    private boolean job_typeProvided;
    private boolean salary_minProvided;
    private boolean pageProvided;
    private boolean limitProvided;

    public GetJobsRequest(String keyword, Integer category_id, String location, String job_type, Integer salary_min, Integer page, Integer limit) throws BusinessException {
        if (keyword!=null){
            this.keyword = keyword;
            keywordProvided = true;
        }
        if (category_id!=null){
            this.category_id = category_id;
            category_idProvided = true;
        }
        if (location!=null&&!location.isBlank()) {
            this.location = location;
            locationProvided = true;
        }
        if (job_type!=null) {
            try {
                this.job_type = JobType.valueOf(job_type);
                job_typeProvided = true;
            } catch (IllegalArgumentException e) {
                throw new BadRequest();
            }
        }
        if (salary_min!=null&&salary_min>0) {
            this.salary_min = salary_min;
            salary_minProvided = true;
        }else if (salary_min!=null) throw new BusinessException("lương tối thiếu không được âm");
        if (page!=null&&page>0) {
            this.page = page;
            pageProvided=true;
        } else if (page!=null) throw new BusinessException("số trang không hợp lệ");
        if (limit!=null&&limit!=0){
            this.limit = limit;
            limitProvided = true;
        }
    }
}
