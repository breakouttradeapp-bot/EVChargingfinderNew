#!/bin/bash

# Create all drawable XML files
cat > app/src/main/res/drawable/bg_network_badge.xml << 'EOF'
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/colorPrimary" />
    <corners android:radius="12dp" />
</shape>
EOF

for icon in my_location list map ev_station flash_on power navigation close phone share refresh filter; do
cat > app/src/main/res/drawable/ic_$icon.xml << 'EOF'
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FF000000"
        android:pathData="M12,2L4.5,20.29l0.71,0.71L12,18l6.79,3 0.71,-0.71z"/>
</vector>
EOF
done

# Create menu
cat > app/src/main/res/menu/menu_main.xml << 'EOF'
<?xml version="1.0" encoding="utf-8"?>
<menu xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto">
    <item android:id="@+id/action_refresh" android:icon="@drawable/ic_refresh"
        android:title="@string/action_refresh" app:showAsAction="ifRoom" />
    <item android:id="@+id/action_filter" android:icon="@drawable/ic_filter"
        android:title="@string/action_filter" app:showAsAction="ifRoom" />
    <item android:id="@+id/action_settings"
        android:title="@string/action_settings" app:showAsAction="never" />
</menu>
EOF

# Create XML configs
cat > app/src/main/res/xml/backup_rules.xml << 'EOF'
<?xml version="1.0" encoding="utf-8"?>
<full-backup-content>
    <exclude domain="sharedpref" path="device.xml" />
</full-backup-content>
EOF

cat > app/src/main/res/xml/data_extraction_rules.xml << 'EOF'
<?xml version="1.0" encoding="utf-8"?>
<data-extraction-rules>
    <cloud-backup><include domain="sharedpref" path="." /></cloud-backup>
</data-extraction-rules>
EOF

cat > app/src/main/res/xml/file_paths.xml << 'EOF'
<?xml version="1.0" encoding="utf-8"?>
<paths>
    <external-path name="external_files" path="." />
    <cache-path name="cache" path="." />
</paths>
EOF

echo "All resources created successfully!"
