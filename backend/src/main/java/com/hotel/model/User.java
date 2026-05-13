package com.hotel.model;

public class User {
    private Long id;
    private String name;
    private String phone;
    private String idCard;
    private MemberLevel memberLevel;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getIdCard() { return idCard; }
    public void setIdCard(String idCard) { this.idCard = idCard; }
    public MemberLevel getMemberLevel() { return memberLevel; }
    public void setMemberLevel(MemberLevel memberLevel) { this.memberLevel = memberLevel; }
}
