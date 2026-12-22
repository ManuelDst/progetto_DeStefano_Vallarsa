module org.example.progetto_destefano_vallarsa {
    requires javafx.controls;
    requires com.google.gson;

    opens org.example.progetto_destefano_vallarsa to com.google.gson;
    exports org.example.progetto_destefano_vallarsa;
}