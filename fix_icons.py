import os
import re

root_dir = r'c:\Users\pavithra\AndroidStudioProjects\MINDCARE\app\src\main\java\com\example\psychcure'

def fix_file(filepath):
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    modified = False
    
    # Check for ArrowBack
    if 'Icons.Default.ArrowBack' in content:
        content = content.replace('Icons.Default.ArrowBack', 'Icons.AutoMirrored.Filled.ArrowBack')
        
        # Ensure import exists
        if 'import androidx.compose.material.icons.automirrored.filled.ArrowBack' not in content and \
           'import androidx.compose.material.icons.automirrored.filled.*' not in content:
            # Find place to add import - after existing material icon imports
            import_line = 'import androidx.compose.material.icons.automirrored.filled.ArrowBack'
            
            # Try to find a good spot (after other icon imports)
            if 'import androidx.compose.material.icons.filled' in content:
                content = re.sub(r'(import androidx\.compose\.material\.icons\.filled\..*\n)', r'\1' + import_line + '\n', content, count=1)
            elif 'import androidx.compose.material.icons.Icons' in content:
                content = content.replace('import androidx.compose.material.icons.Icons', 'import androidx.compose.material.icons.Icons\n' + import_line)
            else:
                # Just add it after package
                content = re.sub(r'(package .*\n)', r'\1\n' + import_line + '\n', content, count=1)
        modified = True

    # Check for Logout
    if 'Icons.Default.Logout' in content:
        content = content.replace('Icons.Default.Logout', 'Icons.AutoMirrored.Filled.Logout')
        if 'import androidx.compose.material.icons.automirrored.filled.Logout' not in content and \
           'import androidx.compose.material.icons.automirrored.filled.*' not in content:
            import_line = 'import androidx.compose.material.icons.automirrored.filled.Logout'
            if 'import androidx.compose.material.icons.automirrored.filled' in content:
                 content = re.sub(r'(import androidx\.compose\.material\.icons\.automirrored\.filled\..*\n)', r'\1' + import_line + '\n', content, count=1)
            elif 'import androidx.compose.material.icons.filled' in content:
                content = re.sub(r'(import androidx\.compose\.material\.icons\.filled\..*\n)', r'\1' + import_line + '\n', content, count=1)
            else:
                content = re.sub(r'(package .*\n)', r'\1\n' + import_line + '\n', content, count=1)
        modified = True

    # Check for Divider -> HorizontalDivider (Material 3)
    if 'Divider(' in content:
        # Check if HorizontalDivider is imported
        content = content.replace('Divider(', 'HorizontalDivider(')
        modified = True

    if modified:
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(content)
        return True
    return False

for root, dirs, files in os.walk(root_dir):
    for file in files:
        if file.endswith('.kt'):
            if fix_file(os.path.join(root, file)):
                print(f"Fixed: {file}")
