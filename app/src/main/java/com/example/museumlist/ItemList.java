package com.example.museumlist;

import java.util.ArrayList;
import java.util.List;

public class ItemList {

    private static ItemList instance;
    private final List<Employee> employees;

    private ItemList() {
        employees = new ArrayList<>();
    }

    public static ItemList get() {
        if (instance == null) {
            instance = new ItemList();
        }
        return instance;
    }

    public List<Employee> all() { return employees; }

    public void clear() { employees.clear(); }

    public void add(Employee e) { employees.add(e); }

    public int size() { return employees.size(); }

    public boolean isEmpty() { return employees.isEmpty(); }

    public Employee findById(String id) {
        if (id == null) return null;
        for (Employee e : employees) {
            if (id.equals(e.getId())) return e;
        }
        return null;
    }

    public boolean removeById(String id) {
        Employee e = findById(id);
        if (e != null) {
            employees.remove(e);
            return true;
        }
        return false;
    }
}
