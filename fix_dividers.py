import os

root_dir = r'c:\Users\pavithra\AndroidStudioProjects\MINDCARE\app\src\main\java\com\example\psychcure'

def fix_file(filepath):
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    new_content = content.replace('HorizontalHorizontalDivider', 'HorizontalDivider')
    new_content = new_content.replace('VerticalHorizontalDivider', 'VerticalDivider')
    new_content = new_content.replace('HorizontalVerticalDivider', 'HorizontalDivider') # Just in case

    if new_content != content:
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(new_content)
        return True
    return False

for root, dirs, files in os.walk(root_dir):
    for file in files:
        if file.endswith('.kt'):
            if fix_file(os.path.join(root, file)):
                print(f"Fixed: {file}")
