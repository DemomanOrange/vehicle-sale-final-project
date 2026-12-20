package com.example.demo.model;

import java.util.Objects;

public class Dealer {
    private Long id;
    private String name;
    private String city;
    private String phone;

    public Dealer() {
    }

    public Dealer(Long id, String name, String city, String phone) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.phone = phone;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Dealer dealer)) return false;
        return Objects.equals(id, dealer.id)
                && Objects.equals(name, dealer.name)
                && Objects.equals(city, dealer.city);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, city);
    }

    @Override
    public String toString() {
        return "Dealer{id=" + id + ", name='" + name + "', city='" + city + "', phone='" + phone + "'}";
    }
}
