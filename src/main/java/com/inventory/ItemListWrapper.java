package com.inventory;

import jakarta.xml.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@XmlRootElement(name = "items")
@XmlAccessorType(XmlAccessType.FIELD)
public class ItemListWrapper {
    @XmlElement(name = "item")
    private List<Item> items = new ArrayList<>();

    public ItemListWrapper() { }
    public ItemListWrapper(List<Item> items) { this.items = items; }

    public List<Item> getItems() {
        return items; }
    public void setItems(List<Item> items) { this.items = items; }
}
