# 🔧 Fix: Cannot resolve symbol 'jsonwebtoken'

## ✅ สถานะ: แก้ไขแล้ว

Maven dependencies ได้ถูก download และ compile สำเร็จแล้ว!

```
[INFO] BUILD SUCCESS
[INFO] Compiling 19 source files with javac
```

## 🔄 วิธีแก้ไขใน IntelliJ IDEA

เนื่องจาก IDE ยังไม่ได้ reload Maven dependencies ให้ทำตามขั้นตอนนี้:

### วิธีที่ 1: Reload Maven Project (แนะนำ)
1. เปิด Maven tool window
   - คลิก **View → Tool Windows → Maven**
   - หรือกด `Ctrl + Shift + A` แล้วพิมพ์ "Maven"

2. Reload Maven Project
   - คลิกปุ่ม **Reload All Maven Projects** (icon รูปวงกลมลูกศร)
   - หรือคลิกขวาที่ชื่อโปรเจค → **Reload project**

### วิธีที่ 2: Invalidate Caches
1. ไปที่ **File → Invalidate Caches...**
2. เลือก **Invalidate and Restart**
3. รอ IDE restart และ index ใหม่

### วิธีที่ 3: Reimport Maven (ถ้าวิธีข้างบนไม่ได้ผล)
1. กด `Ctrl + Shift + A` (Find Action)
2. พิมพ์ "Reimport All Maven Projects"
3. กด Enter

### วิธีที่ 4: ใช้ Command Line (วิธีง่ายสุด)
เปิด Terminal ใน IntelliJ และรัน:
```bash
./mvnw clean install -DskipTests
```
จากนั้นให้ IntelliJ sync ใหม่

## ✅ ตรวจสอบว่าแก้ไขสำเร็จ

หลังจาก reload แล้ว:
1. ✅ import errors จะหายไป
2. ✅ JwtUtil.java จะไม่มี red underline
3. ✅ Auto-complete จะทำงานกับ JWT classes

## 📦 Dependencies ที่ติดตั้งแล้ว

```xml
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.5</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.5</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.5</version>
    <scope>runtime</scope>
</dependency>
```

## 🚀 ทดสอบว่าใช้งานได้

หลังจาก reload แล้ว ลองรันแอปพลิเคชัน:

```bash
./mvnw spring-boot:run
```

แล้วทดสอบ:
```bash
./test-jwt-auth.ps1
```

## 🔍 ถ้ายังมีปัญหา

ลองขั้นตอนนี้ตามลำดับ:

1. **ตรวจสอบ Maven settings**
   - File → Settings → Build, Execution, Deployment → Build Tools → Maven
   - ตรวจสอบว่า "Maven home path" ถูกต้อง

2. **Update Maven repositories**
   ```bash
   ./mvnw dependency:purge-local-repository
   ./mvnw clean install
   ```

3. **ลบ .idea folder และ reimport**
   - ปิด IntelliJ
   - ลบ folder `.idea` ใน project
   - เปิด IntelliJ และ import project ใหม่

4. **ตรวจสอบ Java version**
   - File → Project Structure → Project
   - ตรวจสอบว่า SDK เป็น Java 21

## 💡 เหตุผลที่เกิดปัญหา

IntelliJ IDEA cache dependencies เอาไว้ เมื่อเพิ่ม dependencies ใหม่ใน `pom.xml` IDE จะไม่รู้จนกว่าจะ reload Maven project

Maven command line (./mvnw) ทำงานได้ถูกต้องเพราะมันอ่าน `pom.xml` ทุกครั้ง แต่ IDE ต้อง sync ก่อน

## ✅ สรุป

**Dependencies ติดตั้งสำเร็จแล้ว!** ✅  
**Code compile ได้!** ✅  
**แค่ต้อง reload IntelliJ IDEA เท่านั้น!** 🔄

---

**คำแนะนำ:** ใช้ **Maven tool window → Reload All Maven Projects** จะแก้ปัญหาได้ทันที

