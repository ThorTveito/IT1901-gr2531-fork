module payback.core {
    requires com.fasterxml.jackson.databind;
    
    exports core;                 // so UI can use your Pool/User/etc.
    opens core to com.fasterxml.jackson.databind; // allow Jackson reflection into your model classes
}
