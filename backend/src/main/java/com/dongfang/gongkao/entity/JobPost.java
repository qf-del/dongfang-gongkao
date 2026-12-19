package com.dongfang.gongkao.entity;

/**
 * 招考职位（2023—2027 国考招考简章导入），对应表 job_post
 */
public class JobPost {

    private Long id;
    /** 招考年度，如 2027 */
    private Integer year;
    private String sheet;
    private String deptCode;
    private String deptName;
    private String bureau;
    private String orgNature;
    private String postName;
    private String postAttr;
    private String postDist;
    private String intro;
    private String postCode;
    private String orgLevel;
    private String examType;
    private String headcount;
    private String major;
    private String edu;
    private String degree;
    private String political;
    private String grassYears;
    private String serviceProj;
    private String interviewRatio;
    private String workPlace;
    private String hukouPlace;
    private String remark;
    private String phone;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public String getSheet() { return sheet; }
    public void setSheet(String sheet) { this.sheet = sheet; }

    public String getDeptCode() { return deptCode; }
    public void setDeptCode(String deptCode) { this.deptCode = deptCode; }

    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }

    public String getBureau() { return bureau; }
    public void setBureau(String bureau) { this.bureau = bureau; }

    public String getOrgNature() { return orgNature; }
    public void setOrgNature(String orgNature) { this.orgNature = orgNature; }

    public String getPostName() { return postName; }
    public void setPostName(String postName) { this.postName = postName; }

    public String getPostAttr() { return postAttr; }
    public void setPostAttr(String postAttr) { this.postAttr = postAttr; }

    public String getPostDist() { return postDist; }
    public void setPostDist(String postDist) { this.postDist = postDist; }

    public String getIntro() { return intro; }
    public void setIntro(String intro) { this.intro = intro; }

    public String getPostCode() { return postCode; }
    public void setPostCode(String postCode) { this.postCode = postCode; }

    public String getOrgLevel() { return orgLevel; }
    public void setOrgLevel(String orgLevel) { this.orgLevel = orgLevel; }

    public String getExamType() { return examType; }
    public void setExamType(String examType) { this.examType = examType; }

    public String getHeadcount() { return headcount; }
    public void setHeadcount(String headcount) { this.headcount = headcount; }

    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }

    public String getEdu() { return edu; }
    public void setEdu(String edu) { this.edu = edu; }

    public String getDegree() { return degree; }
    public void setDegree(String degree) { this.degree = degree; }

    public String getPolitical() { return political; }
    public void setPolitical(String political) { this.political = political; }

    public String getGrassYears() { return grassYears; }
    public void setGrassYears(String grassYears) { this.grassYears = grassYears; }

    public String getServiceProj() { return serviceProj; }
    public void setServiceProj(String serviceProj) { this.serviceProj = serviceProj; }

    public String getInterviewRatio() { return interviewRatio; }
    public void setInterviewRatio(String interviewRatio) { this.interviewRatio = interviewRatio; }

    public String getWorkPlace() { return workPlace; }
    public void setWorkPlace(String workPlace) { this.workPlace = workPlace; }

    public String getHukouPlace() { return hukouPlace; }
    public void setHukouPlace(String hukouPlace) { this.hukouPlace = hukouPlace; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
