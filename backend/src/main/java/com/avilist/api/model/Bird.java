package com.avilist.api.model;

public class Bird
{
    private int birdId;
    private String scientificName;
    private String commonName;
    private String authority;
    private String birdRange;
    private String extinctStatus;
    private int genusId;
    private Integer iucnCategoryId;

    public int getBirdId()
    {
        return birdId;
    }

    public void setBirdId(int birdId)
    {
        this.birdId = birdId;
    }

    public String getScientificName()
    {
        return scientificName;
    }

    public void setScientificName(String scientificName)
    {
        this.scientificName = scientificName;
    }

    public String getCommonName()
    {
        return commonName;
    }

    public void setCommonName(String commonName)
    {
        this.commonName = commonName;
    }

    public String getAuthority()
    {
        return authority;
    }

    public void setAuthority(String authority)
    {
        this.authority = authority;
    }

    public String getBirdRange()
    {
        return birdRange;
    }

    public void setBirdRange(String birdRange)
    {
        this.birdRange = birdRange;
    }

    public String getExtinctStatus()
    {
        return extinctStatus;
    }

    public void setExtinctStatus(String extinctStatus)
    {
        this.extinctStatus = extinctStatus;
    }

    public int getGenusId()
    {
        return genusId;
    }

    public void setGenusId(int genusId)
    {
        this.genusId = genusId;
    }

    public Integer getIucnCategoryId()
    {
        return iucnCategoryId;
    }

    public void setIucnCategoryId(Integer iucnCategoryId)
    {
        this.iucnCategoryId = iucnCategoryId;
    }
}