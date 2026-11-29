from pathlib import Path
import secrets,base64
p=Path('.env')
values={'DB_USER':'techlab_app','DB_PASSWORD':secrets.token_hex(20),'MYSQL_ROOT_PASSWORD':secrets.token_hex(20),'TECHLAB_ADMIN_PASSWORD':secrets.token_hex(16),'TECHLAB_STUDENT_PASSWORD':secrets.token_hex(16),'TECHLAB_STUDENT_USER':'user','TECHLAB_JWT_SECRET_B64':base64.b64encode(secrets.token_bytes(32)).decode(),'SPRING_PROFILES_ACTIVE':'lab'}
try:
    with p.open('x') as f: f.write(''.join(f'{k}={v}\n' for k,v in values.items()))
    print('.env creado; consulte las credenciales localmente')
except FileExistsError: print('.env existente conservado')
