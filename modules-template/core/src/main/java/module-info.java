module payback.core {
    exports core;                 // so UI can use your Pool/User/etc.
    // maybe keep: opens core to gson; // allow Gson reflection into your model classes
}
