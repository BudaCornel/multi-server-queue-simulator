module com.example.pt2025_30422_buda_cornel_assigment2 {
    requires javafx.controls;
    requires javafx.graphics;


    exports com.example.pt2025_30422_buda_cornel_assigment2.businessLogic;
    exports com.example.pt2025_30422_buda_cornel_assigment2.model;


    exports  com.example.pt2025_30422_buda_cornel_assigment2.GUI;
    opens    com.example.pt2025_30422_buda_cornel_assigment2.GUI to javafx.graphics;
}
