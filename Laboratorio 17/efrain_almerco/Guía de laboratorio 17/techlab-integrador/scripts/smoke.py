import os,json,uuid
from urllib.request import Request,urlopen
from urllib.error import HTTPError
base='http://127.0.0.1:8080'
def call(path,expected,method='GET',data=None,token=None):
    h={'Content-Type':'application/json'}
    if token:h['Authorization']='Bearer '+token
    try:
        with urlopen(Request(base+path,data=None if data is None else json.dumps(data).encode(),headers=h,method=method),timeout=10) as r: status,body=r.status,r.read()
    except HTTPError as e:status,body=e.code,e.read()
    assert status==expected,(method,path,status,expected)
    print(method,path,status)
    return json.loads(body) if body else None
path='/api/courses'
call(path,401);call(path,401,token='invalid')
def login(name,pw):return call('/api/auth/token',200,'POST',{'username':name,'password':pw})['access_token']
admin=login(os.getenv('TECHLAB_ADMIN_USER','admin'),os.environ['TECHLAB_ADMIN_PASSWORD']);user=login(os.getenv('TECHLAB_STUDENT_USER','user'),os.environ['TECHLAB_STUDENT_PASSWORD'])
rows=call(path,200,token=user);cat=rows[0]['categoryId'] if rows else 1
payload={'name':'Smoke '+uuid.uuid4().hex,'price':85.50,'categoryId':cat}
call(path,403,'POST',payload,user);call(path,400,'POST',{**payload,'price':-1},admin);call(path,400,'POST',{**payload,'categoryId':999999},admin)
c=call(path,201,'POST',payload,admin);item=path+'/'+str(c['id'])
try:
    call(item,200,token=admin);call(item,200,'PUT',{**payload,'price':99},admin)
finally:call(item,204,'DELETE',token=admin)
call(item,404,token=admin)
