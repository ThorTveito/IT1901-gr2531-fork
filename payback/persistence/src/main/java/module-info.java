module payback.persistence {
    requires transitive payback.core;
    requires com.fasterxml.jackson.databind;
    
    exports persistence;
}