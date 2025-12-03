package com.example.chefmasterdb.database;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import java.io.File;

public class XMLManager {

    public static <T> T readXML(T object, String filePath) {
        try {
            JAXBContext context = JAXBContext.newInstance(object.getClass());
            Unmarshaller unmarshaller = context.createUnmarshaller();
            return (T) unmarshaller.unmarshal(new File("src/main/resources/" + filePath));
        } catch (JAXBException e) {
            System.err.println("❌ Error leyendo el XML de conexión");
            e.printStackTrace();
            return null;
        }
    }
}

