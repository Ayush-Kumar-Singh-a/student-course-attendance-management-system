let user=null, students=[], courses=[], modal;

const $=id=>document.getElementById(id);

async function api(url,opts={}) {
    const res=await fetch(url,{credentials:"include",headers:{"Content-Type":"application/json"},...opts});
    if(!res.ok){let m="Request failed";try{let x=await res.json();m=x.message||x.error||m}catch(e){}throw new Error(m)}
    const t=await res.text(); return t?JSON.parse(t):null;
}

document.addEventListener("DOMContentLoaded",async()=>{
    modal=new bootstrap.Modal($("studentModal"));
    $("attDate").value=new Date().toISOString().slice(0,10);
    $("loginForm").addEventListener("submit",login);
    $("studentForm").addEventListener("submit",saveStudent);
    $("attendanceForm").addEventListener("submit",markAttendance);
    $("studentSearch").addEventListener("input",loadStudents);
    try{user=await api("/api/auth/me");showDashboard()}catch(e){}
});

async function login(e){
    e.preventDefault();
    try{
        user=await api("/api/auth/login",{method:"POST",body:JSON.stringify({username:$("username").value,password:$("password").value})});
        showDashboard();
    }catch(e){$("loginError").innerHTML=`<div class="alert alert-danger">${e.message}</div>`}
}

function showDashboard(){
    $("loginPage").classList.add("d-none");$("dashboardPage").classList.remove("d-none");
    $("welcome").textContent=`Logged in as ${user.username} • ${user.role}`;
    if(user.role==="FACULTY"){
        $("dashboardTitle").textContent="Faculty Dashboard";
        $("facultyDashboard").classList.remove("d-none");loadFaculty();
    }else{
        $("dashboardTitle").textContent="Student Dashboard";
        $("studentDashboard").classList.remove("d-none");loadStudent(user.studentId);
    }
}

async function logout(){await api("/api/auth/logout",{method:"POST"});location.reload()}

async function loadFaculty(){
    await loadStudents();
    await loadCourses();
    updateCount();
}

async function loadStudents(){
    const q=$("studentSearch").value;
    students=await api("/api/students"+(q?"?search="+encodeURIComponent(q):""));
    $("studentCount").textContent=students.length;
    renderStudents();
    fillStudentSelects();
}

function renderStudents(){
    $("studentTable").innerHTML=students.map(s=>`
    <tr><td>${s.rollNo}</td><td>${s.name}</td><td>${s.email||"-"}</td><td>${s.department||"-"}</td><td>${s.semester||"-"}</td>
    <td>${s.courses?.map(c=>`<span class="badge text-bg-light me-1">${c.code}</span>`).join("")||"-"}</td>
    <td><button class="btn btn-sm btn-outline-primary" onclick="editStudent(${s.id})">Edit</button>
    <button class="btn btn-sm btn-outline-danger" onclick="deleteStudent(${s.id})">Delete</button></td></tr>`).join("");
}

function fillStudentSelects(){
    const html=students.map(s=>`<option value="${s.id}">${s.rollNo} - ${s.name}</option>`).join("");
    $("enrollStudent").innerHTML=html;$("attStudent").innerHTML=html;
}

async function loadCourses(){
    courses=await api("/api/courses");
    $("courseCount").textContent=courses.length;
    $("courseTable").innerHTML=courses.map(c=>`
    <tr><td>${c.code}</td><td>${c.name}</td><td>${c.facultyName||"-"}</td><td>${students.filter(s => s.courses?.some(sc => sc.id === c.id)).length}</td>
    <td><button class="btn btn-sm btn-outline-danger" onclick="deleteCourse(${c.id})">Delete</button></td></tr>`).join("");
    const opts=courses.map(c=>`<option value="${c.id}">${c.code} - ${c.name}</option>`).join("");
    $("enrollCourse").innerHTML=opts;$("attCourse").innerHTML=opts;
}

async function updateCount(){
    let total=0;
    for(const s of students){try{total+=(await api(`/api/attendance/student/${s.id}`)).length}catch(e){}}
    $("attendanceCount").textContent=total;
}

function openStudent(){
    $("studentForm").reset();$("editId").value="";$("modalTitle").textContent="Add Student";modal.show();
}

function editStudent(id){
    const s=students.find(x=>x.id===id);if(!s)return;
    $("editId").value=s.id;$("rollNo").value=s.rollNo;$("studentName").value=s.name;
    $("email").value=s.email||"";$("phone").value=s.phone||"";$("department").value=s.department||"";
    $("semester").value=s.semester||"";$("modalTitle").textContent="Edit Student";modal.show();
}

async function saveStudent(e){
    e.preventDefault();const id=$("editId").value;
    const data={rollNo:$("rollNo").value,name:$("studentName").value,email:$("email").value,phone:$("phone").value,department:$("department").value,semester:$("semester").value?Number($("semester").value):null};
    try{await api(id?`/api/students/${id}`:"/api/students",{method:id?"PUT":"POST",body:JSON.stringify(data)});modal.hide();await loadStudents();alert("Student saved successfully")}catch(e){alert(e.message)}
}

async function deleteStudent(id){
    if(!confirm("Delete this student?"))return;
    try{await api(`/api/students/${id}`,{method:"DELETE"});await loadStudents()}catch(e){alert(e.message)}
}

async function addCourse(){
    const code=$("courseCode").value.trim(),name=$("courseName").value.trim(),facultyName=$("facultyName").value.trim();
    if(!code||!name)return alert("Enter course code and name.");
    try{await api("/api/courses",{method:"POST",body:JSON.stringify({code,name,facultyName})});$("courseCode").value="";$("courseName").value="";$("facultyName").value="";await loadCourses();alert("Course added")}catch(e){alert(e.message)}
}

async function deleteCourse(id){
    if(!confirm("Delete this course?"))return;
    try{await api(`/api/courses/${id}`,{method:"DELETE"});await loadCourses()}catch(e){alert("Cannot delete a course with related records. Remove dependencies first.")}
}

async function enrollStudent(){
    const sid=$("enrollStudent").value,cid=$("enrollCourse").value;
    try{
        await api(`/api/courses/${cid}/enroll/${sid}`,{method:"POST"});
        $("enrollMessage").innerHTML='<div class="alert alert-success">Student enrolled successfully.</div>';
        await loadStudents();await loadCourses();
    }catch(e){$("enrollMessage").innerHTML=`<div class="alert alert-danger">${e.message}</div>`}
}

async function markAttendance(e){
    e.preventDefault();
    try{
        await api("/api/attendance",{method:"POST",body:JSON.stringify({studentId:Number($("attStudent").value),courseId:Number($("attCourse").value),date:$("attDate").value,present:$("attStatus").value==="true"})});
        alert("Attendance saved successfully.");updateCount();
    }catch(e){alert(e.message)}
}

async function loadStudent(id){
    const summary=await api(`/api/attendance/student/${id}/summary`),s=summary.student;
    $("myName").textContent=s.name;$("myPercentage").textContent=summary.percentage+"%";
    const history=await api(`/api/attendance/student/${id}`);
    $("myClasses").textContent=history.length;
    $("profile").innerHTML=`<p><b>Roll No:</b> ${s.rollNo}</p><p><b>Email:</b> ${s.email||"-"}</p><p><b>Phone:</b> ${s.phone||"-"}</p><p><b>Department:</b> ${s.department||"-"}</p><p><b>Semester:</b> ${s.semester||"-"}</p>`;
    $("myCourses").innerHTML=(s.courses||[]).map(c=>`<div class="course-item"><b>${c.name}</b><div class="course-code">${c.code} • ${c.facultyName||"Faculty"}</div><span id="pct-${c.id}" class="badge text-bg-primary mt-2">Loading...</span></div>`).join("")||"<p class='text-muted'>No courses enrolled.</p>";
    for(const c of s.courses||[]){try{const p=await api(`/api/attendance/student/${id}/course/${c.id}/percentage`);$("pct-"+c.id).textContent=p.percentage+"% attendance"}catch(e){}}
    $("history").innerHTML=history.map(a=>`<tr><td>${a.date}</td><td>${a.course.name}</td><td>${a.course.code}</td><td><span class="badge ${a.present?"text-bg-success":"text-bg-danger"}">${a.present?"Present":"Absent"}</span></td></tr>`).join("")||"<tr><td colspan='4' class='text-muted'>No attendance records.</td></tr>";
}
