package com.example.chefmasterdb.database;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "connection")
public class ConnectionProperties {
    private String profile;
    private String url;
    private String user;
    private String password;

    @XmlElement(name = "profile")
    public String getProfile() {
        return profile;
    }
    public void setProfile(String profile) {
        this.profile = profile;
    }

    @XmlElement(name = "url")
    public String getUrl() {
        return url;
    }
    public void setUrl(String url) {
        this.url = url;
    }

    @XmlElement(name = "user")
    public String getUser() {
        return user;
    }
    public void setUser(String user) {
        this.user = user;
    }

    @XmlElement(name = "password")
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "ConnectionProperties{" +
                "profile='" + profile + '\'' +
                ", url='" + url + '\'' +
                ", user='" + user + '\'' +
                ", password='" + (password == null || password.isEmpty() ? "<empty>" : "<hidden>") + '\'' +
                '}';
    }
}
