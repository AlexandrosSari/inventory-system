package com.inventory;

import jakarta.xml.bind.*;
import java.io.File;
import java.util.ArrayList;

public class XmlUtil {
    public static void saveToXml(ItemListWrapper wrapper, String filePath) throws Exception {
        JAXBContext context = JAXBContext.newInstance(ItemListWrapper.class);
        Marshaller marshaller = context.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
        marshaller.marshal(wrapper, new File(filePath));
    }

    public static ItemListWrapper loadFromXml(String filePath) throws Exception {
        File f = new File(filePath);
        if (!f.exists()) return new ItemListWrapper(new ArrayList<>());
        JAXBContext context = JAXBContext.newInstance(ItemListWrapper.class);
        Unmarshaller unmarshaller = context.createUnmarshaller();
        return (ItemListWrapper) unmarshaller.unmarshal(f);
    }
}

