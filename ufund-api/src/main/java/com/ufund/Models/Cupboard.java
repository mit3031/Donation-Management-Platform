package com.ufund.Models;

import java.util.List;
public class Cupboard {

    private List<Need> needs;
    private String Name;
    private List<Receiver> receivers;

    public Cupboard(String name, List<Need> needs, List<Receiver> receivers) {
        this.Name = name;
        this.needs = needs; //need another constructor where only pass name and the needs and receivers will be pulled automatically with calls to DAO methods
        this.receivers = receivers;
    }

    public List<Need> getNeeds() {
        return needs;
    }
   
    public String getName() {
        return Name;
    }
  
    public List<Receiver> getReceivers() {
        return receivers;
    }

    @Override
    public String toString() {
        return "Cupboard{" +
                "needs=" + needs +
                ", Name='" + Name + '\'' +
                ", receivers=" + receivers +
                '}';
    }

}
