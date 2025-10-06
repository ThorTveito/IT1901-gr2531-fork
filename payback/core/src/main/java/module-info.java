module payback.core {
    exports core;                 // so other modules can use your Pool/User/etc.
    
    // Open core package to Jackson for serialization (needed by persistence module)
    opens core;
}
