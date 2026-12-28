package com.madrasti.staffregister

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

private val Navy = Color(0xFF17365D)
private val Teal = Color(0xFF168C91)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = StaffDatabase.get(this).staffDao()
        setContent { MaterialTheme(colorScheme = lightColorScheme(primary = Navy, secondary = Teal)) {
            StaffApp(dao)
        } }
    }
}

private data class Field(val label: String, val key: String)
private val fields = listOf(
    Field("الاسم الرباعي", "fullName"), Field("اللقب", "surname"),
    Field("اسم الأم الثلاثي", "motherName"), Field("لقب الأم", "motherSurname"),
    Field("تاريخ الميلاد (يوم/شهر/سنة)", "birthDate"), Field("سنة التخرج", "graduationYear"),
    Field("اسم المعهد أو الكلية", "college"), Field("الشهادة", "certificate"),
    Field("تاريخ أول مباشرة", "firstStartDate"), Field("تاريخ المباشرة الحالية بالمدرسة", "currentStartDate"),
    Field("عنوان السكن", "homeAddress"), Field("العنوان الوظيفي", "jobTitle"),
    Field("الدرجة", "grade"), Field("المرحلة", "stage"), Field("الراتب الاسمي", "nominalSalary"),
    Field("التصنيف (عقد أم ملاك)", "employmentType"), Field("المدرسة المكلّف منها", "assignedFromSchool"),
    Field("رقم كتاب التكليف (منها)", "assignmentFromNumber"), Field("تاريخ كتاب التكليف (منها)", "assignmentFromDate"),
    Field("رقم الموبايل", "mobile"), Field("الاختصاص", "specialization"), Field("الجنس", "gender"),
    Field("رقم البطاقة الوطنية الموحدة", "nationalCard"), Field("الرقم العائلي", "familyNumber"),
    Field("الرقم الوظيفي", "jobNumber"), Field("الحالة الاجتماعية", "maritalStatus"),
    Field("الحالة الوظيفية", "jobStatus"), Field("الدورات للعام السابق", "previousYearCourses"),
    Field("نوع الكادر", "staffType"), Field("مسقط الرأس", "birthplace"),
    Field("الرقم الإحصائي", "statisticalNumber"), Field("المدرسة المكلّف إليها", "assignedToSchool"),
    Field("رقم كتاب التكليف (إليها)", "assignmentToNumber"), Field("تاريخ كتاب التكليف (إليها)", "assignmentToDate")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StaffApp(dao: StaffDao) {
    val scope = rememberCoroutineScope()
    val staff by dao.observeAll().collectAsState(initial = emptyList())
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Staff?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Staff?>(null) }
    val visible = remember(staff, query) {
        if (query.isBlank()) staff else staff.filter {
            it.fullName.contains(query, true) || it.jobNumber.contains(query, true) ||
                it.specialization.contains(query, true)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Column {
                    Text("سجل الكادر المدرسي", fontWeight = FontWeight.Bold)
                    Text("إدارة بيانات الموظفين", fontSize = 12.sp, color = Color.Gray)
                } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF5F8FC))
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; showForm = true },
                containerColor = Teal, contentColor = Color.White) {
                Icon(Icons.Default.Add, contentDescription = "إضافة موظف")
            }
        },
        containerColor = Color(0xFFF5F8FC)
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Navy)) {
                    Column(Modifier.padding(14.dp)) {
                        Text("إجمالي الكادر", color = Color.White)
                        Text("${staff.size}", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(14.dp)) {
                        Text("عقد", color = Color.Gray)
                        Text("${staff.count { it.employmentType == "عقد" }}", color = Teal, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(),
                placeholder = { Text("ابحث بالاسم أو الرقم الوظيفي أو الاختصاص") },
                leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true,
                shape = RoundedCornerShape(14.dp))
            Spacer(Modifier.height(12.dp))
            if (visible.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("لا توجد سجلات بعد. اضغط + لإضافة موظف.", color = Color.Gray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(visible, key = { it.id }) { person ->
                        Card(Modifier.fillMaxWidth().clickable { selected = person },
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(2.dp)) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (person.photoUri.isNotBlank()) {
                                    AsyncImage(Uri.parse(person.photoUri), null,
                                        Modifier.size(58.dp).clip(CircleShape))
                                } else {
                                    Box(Modifier.size(58.dp).clip(CircleShape).background(Color(0xFFE4EDF5)),
                                        contentAlignment = Alignment.Center) {
                                        Text(person.fullName.take(1).ifBlank { "؟" }, color = Navy, fontSize = 22.sp)
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("${person.fullName} ${person.surname}".trim(),
                                        fontWeight = FontWeight.Bold, color = Navy)
                                    Text("${person.jobTitle} • ${person.specialization}",
                                        color = Color.Gray, fontSize = 12.sp)
                                    Text("الرقم الوظيفي: ${person.jobNumber.ifBlank { "—" }}",
                                        color = Teal, fontSize = 11.sp)
                                }
                                IconButton(onClick = { editing = person; showForm = true }) {
                                    Icon(Icons.Default.Edit, "تعديل", tint = Teal)
                                }
                                IconButton(onClick = { scope.launch { dao.delete(person) } }) {
                                    Icon(Icons.Default.Delete, "حذف", tint = Color(0xFFC84C4C))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        StaffForm(initial = editing, onDismiss = { showForm = false },
            onSave = { item ->
                scope.launch { dao.insert(item) }
                showForm = false
            })
    }
    selected?.let { person ->
        AlertDialog(onDismissRequest = { selected = null },
            title = { Text("${person.fullName} ${person.surname}") },
            text = { Column {
                if (person.photoUri.isNotBlank()) AsyncImage(Uri.parse(person.photoUri), null,
                    Modifier.fillMaxWidth().height(150.dp))
                Text("الاختصاص: ${person.specialization}")
                Text("الهاتف: ${person.mobile}")
                Text("الرقم الوظيفي: ${person.jobNumber}")
                Text("التصنيف: ${person.employmentType}")
            } },
            confirmButton = { TextButton(onClick = { selected = null }) { Text("إغلاق") } })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StaffForm(initial: Staff?, onDismiss: () -> Unit, onSave: (Staff) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var photo by remember { mutableStateOf(initial?.photoUri ?: "") }
    val values = remember {
        mutableStateMapOf<String, String>().apply {
            fields.forEach { f ->
                val v = initial?.let { s -> readStaffValue(s, f.key) } ?: ""
                put(f.key, v)
            }
        }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            try { context.contentResolver.takePersistableUriPermission(it, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            catch (_: Exception) {}
            photo = it.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth(),
        title = { Text(if (initial == null) "إضافة موظف جديد" else "تعديل بيانات الموظف") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.heightIn(max = 560.dp)) {
                item {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        if (photo.isNotBlank()) AsyncImage(Uri.parse(photo), null,
                            Modifier.size(104.dp).clip(CircleShape))
                        else Box(Modifier.size(104.dp).clip(CircleShape).background(Color(0xFFE4EDF5)),
                            contentAlignment = Alignment.Center) { Text("الصورة الشخصية", color = Navy) }
                        TextButton(onClick = { picker.launch(arrayOf("image/*")) }) { Text("اختيار صورة من الهاتف") }
                    }
                }
                items(fields) { field ->
                    OutlinedTextField(
                        value = values[field.key] ?: "",
                        onValueChange = { values[field.key] = it },
                        label = { Text(field.label) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(buildStaff(initial?.id ?: 0, photo, values)) }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

private fun readStaffValue(s: Staff, key: String): String = when(key) {
    "fullName" -> s.fullName; "surname" -> s.surname; "motherName" -> s.motherName
    "motherSurname" -> s.motherSurname; "birthDate" -> s.birthDate; "graduationYear" -> s.graduationYear
    "college" -> s.college; "certificate" -> s.certificate; "firstStartDate" -> s.firstStartDate
    "currentStartDate" -> s.currentStartDate; "homeAddress" -> s.homeAddress; "jobTitle" -> s.jobTitle
    "grade" -> s.grade; "stage" -> s.stage; "nominalSalary" -> s.nominalSalary
    "employmentType" -> s.employmentType; "assignedFromSchool" -> s.assignedFromSchool
    "assignmentFromNumber" -> s.assignmentFromNumber; "assignmentFromDate" -> s.assignmentFromDate
    "mobile" -> s.mobile; "specialization" -> s.specialization; "gender" -> s.gender
    "nationalCard" -> s.nationalCard; "familyNumber" -> s.familyNumber; "jobNumber" -> s.jobNumber
    "maritalStatus" -> s.maritalStatus; "jobStatus" -> s.jobStatus
    "previousYearCourses" -> s.previousYearCourses; "staffType" -> s.staffType
    "birthplace" -> s.birthplace; "statisticalNumber" -> s.statisticalNumber
    "assignedToSchool" -> s.assignedToSchool; "assignmentToNumber" -> s.assignmentToNumber
    "assignmentToDate" -> s.assignmentToDate; else -> ""
}

private fun buildStaff(id: Long, photo: String, v: Map<String, String>) = Staff(
    id=id, fullName=v["fullName"].orEmpty(), surname=v["surname"].orEmpty(),
    motherName=v["motherName"].orEmpty(), motherSurname=v["motherSurname"].orEmpty(),
    birthDate=v["birthDate"].orEmpty(), graduationYear=v["graduationYear"].orEmpty(),
    college=v["college"].orEmpty(), certificate=v["certificate"].orEmpty(),
    firstStartDate=v["firstStartDate"].orEmpty(), currentStartDate=v["currentStartDate"].orEmpty(),
    homeAddress=v["homeAddress"].orEmpty(), jobTitle=v["jobTitle"].orEmpty(),
    grade=v["grade"].orEmpty(), stage=v["stage"].orEmpty(), nominalSalary=v["nominalSalary"].orEmpty(),
    employmentType=v["employmentType"].orEmpty(), assignedFromSchool=v["assignedFromSchool"].orEmpty(),
    assignmentFromNumber=v["assignmentFromNumber"].orEmpty(), assignmentFromDate=v["assignmentFromDate"].orEmpty(),
    mobile=v["mobile"].orEmpty(), specialization=v["specialization"].orEmpty(), gender=v["gender"].orEmpty(),
    nationalCard=v["nationalCard"].orEmpty(), familyNumber=v["familyNumber"].orEmpty(), jobNumber=v["jobNumber"].orEmpty(),
    maritalStatus=v["maritalStatus"].orEmpty(), jobStatus=v["jobStatus"].orEmpty(),
    previousYearCourses=v["previousYearCourses"].orEmpty(), staffType=v["staffType"].orEmpty(),
    birthplace=v["birthplace"].orEmpty(), statisticalNumber=v["statisticalNumber"].orEmpty(),
    assignedToSchool=v["assignedToSchool"].orEmpty(), assignmentToNumber=v["assignmentToNumber"].orEmpty(),
    assignmentToDate=v["assignmentToDate"].orEmpty(), photoUri=photo
)
