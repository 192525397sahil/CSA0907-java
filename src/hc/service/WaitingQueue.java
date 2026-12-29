package hc.service;

import hc.model.Appointment;

public class WaitingQueue {
    private final Appointment[] items;
    private int size;

    public WaitingQueue(int capacity) { items = new Appointment[capacity]; }

    public boolean add(Appointment a) {
        if (size == items.length) return false;
        items[size++] = a;
        return true;
    }
    public Appointment next() {
        if (size == 0) return null;
        int best = 0;
        for (int i = 1; i < size; i++) {
            int p = items[i].getPatient().calculatePriority();
            int q = items[best].getPatient().calculatePriority();
            if (p > q || (p == q && items[i].getToken() < items[best].getToken()))
                best = i;
        }
        Appointment chosen = items[best];
        items[best] = items[--size];
        items[size] = null;
        return chosen;
    }
    public int size() { return size; }
}
