"use client";

import { useState, useEffect } from "react";
import ScheduleTable from "./components/ScheduleTable";
import { exportSchedulePDF } from "./utils/pdfExport";

export default function HomePage() {
  const [teachers, setTeachers] = useState([]);
  const [classes, setClasses] = useState([]);
  const [lessons, setLessons] = useState([]);
  const [schedule, setSchedule] = useState([]);
  const [loading, setLoading] = useState(true);

  // Modal State
  const [selectedTeacher, setSelectedTeacher] = useState(null);
  const [showAddLesson, setShowAddLesson] = useState(false);
  const [showAddTeacher, setShowAddTeacher] = useState(false);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [teacherRes, classRes, lessonRes] = await Promise.all([
          fetch("http://localhost:8080/teacher/getAllTeachers"),
          fetch("http://localhost:8080/classRoom/getAllClasses"),
          fetch("http://localhost:8080/lesson/getAllLessons"),
        ]);
        setTeachers(await teacherRes.json());
        setClasses(await classRes.json());
        setLessons(await lessonRes.json());
      } catch (err) {
        console.error(err);
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, []);

  const handleGenerateSchedule = async () => {
    setSchedule([]);
    try {
      const res = await fetch("http://localhost:8080/schedules/generate?saveToDb=false", { method: "POST" });
      const data = await res.json();
      setSchedule(data);
    } catch (err) {
      console.error(err);
    }
  };

  const handleSaveSchedule = async () => {
    try {
      const res = await fetch("http://localhost:8080/schedules/generate?saveToDb=true", { method: "POST" });
      const data = await res.json();
      setSchedule(data);
      alert("Ders programı kaydedildi!");
    } catch (err) {
      console.error(err);
    }
  };

  const handleDownloadPDF = async () => {
    await exportSchedulePDF(schedule, teachers, lessons, classes);
  };

  if (loading) return <div>Yükleniyor...</div>;

  return (
    <div style={{ padding: "20px", maxWidth: "1200px", margin: "0 auto", background: "linear-gradient(135deg, #f8fafc 0%, #e0e7ff 100%)", borderRadius: "18px", minHeight: "100vh" }}>
      <h1 style={{ fontSize: "32px", fontWeight: "bold", marginBottom: "24px", color: "#3730a3", textAlign: "center", textShadow: "0 2px 8px #e0e7ff" }}>
        Ders Programı
      </h1>

      {/* Butonlar */}
      <div style={{ marginBottom: "28px", textAlign: "center" }}>
        <button onClick={handleGenerateSchedule} style={buttonStyle("#6366f1", "#818cf8")}>Otomatik Program Oluştur</button>
        {schedule.length > 0 && (
          <>
            <button onClick={handleSaveSchedule} style={buttonStyle("#10b981", "#34d399")}>Kaydet</button>
            <button onClick={handleDownloadPDF} style={buttonStyle("#f59e42", "#fbbf24")}>PDF İndir</button>
            <button onClick={() => setShowAddLesson(true)} style={buttonStyle("#6366f1", "#818cf8")}>Ders Ekle</button>
            <button onClick={() => setShowAddTeacher(true)} style={buttonStyle("#6366f1", "#818cf8")}>Öğretmen Ekle</button>
          </>
        )}
      </div>

      <hr style={{ margin: "32px 0", borderTop: "2px solid #6366f1" }} />

      {/* Öğretmenler */}
      <section style={{ marginBottom: "32px" }}>
        <h2 style={{ fontSize: "22px", fontWeight: "bold", marginBottom: "16px", color: "#6366f1" }}>Öğretmenler</h2>
        <div style={{ display: "flex", flexWrap: "wrap", gap: "18px" }}>
          {teachers.map((t) => (
            <div
              key={t.id}
              style={teacherCardStyle}
              onClick={() => setSelectedTeacher(t)}
            >
              <p style={{ fontWeight: "bold", fontSize: "18px", color: "#3730a3" }}>{t.firstName} {t.lastName}</p>
              <p>Ders: <span style={{ color: "#6366f1" }}>{t.subject}</span></p>
              <p>
                Uygun Saatler:{" "}
                <span style={{ color: "#10b981" }}>
                  {Array.from(new Set(t.availabilities?.map(a => `${a.startTime}-${a.endTime}`))).join(", ")}
                </span>
              </p>
            </div>
          ))}
        </div>
      </section>

      {/* DutySchedules Modal */}
      {selectedTeacher && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg shadow-lg p-6 w-96 max-h-[80vh] overflow-y-auto">
            <h3 className="font-bold text-lg mb-4">{selectedTeacher.firstName} {selectedTeacher.lastName} - Nöbet Programı</h3>
            {selectedTeacher.dutySchedules?.length > 0 ? (
              <ul className="list-disc pl-5">
                {selectedTeacher.dutySchedules.map((d, idx) => (
                  <li key={idx}>{d.day} | {d.startTime} - {d.endTime} | {d.area}</li>
                ))}
              </ul>
            ) : (
              <p>Bu öğretmenin nöbet programı bulunmamaktadır.</p>
            )}
            <button className="mt-4 px-3 py-1 bg-red-500 text-white rounded hover:bg-red-600" onClick={() => setSelectedTeacher(null)}>Kapat</button>
          </div>
        </div>
      )}

      {/* Sınıflar */}
      <section style={{ marginBottom: "32px" }}>
        <h2 style={{ fontSize: "22px", fontWeight: "bold", marginBottom: "16px", color: "#6366f1" }}>Sınıflar</h2>
        <div style={{ display: "flex", flexWrap: "wrap", gap: "18px" }}>
          {classes.map((c) => (
            <div key={c.id} style={classCardStyle}><p>{c.name}</p></div>
          ))}
        </div>
      </section>

      <hr style={{ margin: "32px 0", borderTop: "2px solid #6366f1" }} />

      {/* Ders Programı */}
      <section style={scheduleSectionStyle}>
        <h2 style={scheduleHeaderStyle}>Ders Programı</h2>
        <div style={{ overflowX: "auto" }}>
          <ScheduleTable schedule={schedule} teachers={teachers} lessons={lessons} classes={classes} />
        </div>
      </section>

      {/* Ders Ekle Modal */}
      {showAddLesson && (
        <Modal title="Ders Ekle" onClose={() => setShowAddLesson(false)}>
          {/* Form elemanlarını buraya ekle */}
          <form
  onSubmit={async (e) => {
    e.preventDefault();
    const lessonData = {
      name: e.target.name.value,
      duration: parseInt(e.target.duration.value)
    };
    try {
      const res = await fetch("http://localhost:8080/lesson/create", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(lessonData)
      });
      const newLesson = await res.json();
      setLessons(prev => [...prev, newLesson]);
      setShowAddLesson(false);
    } catch (err) {
      console.error(err);
    }
  }}
>
  <input name="name" placeholder="Ders Adı" required className="mb-2 p-2 border rounded w-full"/>
  <input name="duration" type="number" placeholder="Süre (saat)" required className="mb-2 p-2 border rounded w-full"/>
  <button type="submit" className="bg-green-500 text-white px-4 py-2 rounded hover:bg-green-600">Kaydet</button>
</form>

        </Modal>
      )}

      {/* Öğretmen Ekle Modal */}
      {showAddTeacher && (
        <Modal title="Öğretmen Ekle" onClose={() => setShowAddTeacher(false)}>
          {/* Form elemanlarını buraya ekle */}
          <form
  onSubmit={async (e) => {
    e.preventDefault();
    const teacherData = {
      firstName: e.target.firstName.value,
      lastName: e.target.lastName.value,
      subject: e.target.subject.value,
      availabilities: [
        {
          startTime: e.target.startTime.value,
          endTime: e.target.endTime.value
        }
      ]
    };
    try {
      const res = await fetch("http://localhost:8080/teacher/create", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(teacherData)
      });
      const newTeacher = await res.json();
      setTeachers(prev => [...prev, newTeacher]);
      setShowAddTeacher(false);
    } catch (err) {
      console.error(err);
    }
  }}
>
  <input name="firstName" placeholder="Ad" required className="mb-2 p-2 border rounded w-full"/>
  <input name="lastName" placeholder="Soyad" required className="mb-2 p-2 border rounded w-full"/>
  <input name="subject" placeholder="Branş" required className="mb-2 p-2 border rounded w-full"/>
  <input name="startTime" type="time" placeholder="Başlangıç" required className="mb-2 p-2 border rounded w-full"/>
  <input name="endTime" type="time" placeholder="Bitiş" required className="mb-2 p-2 border rounded w-full"/>
  <button type="submit" className="bg-green-500 text-white px-4 py-2 rounded hover:bg-green-600">Kaydet</button>
</form>

        </Modal>
      )}

    </div>
  );
}

// Ortak stiller ve yardımcı componentler
const buttonStyle = (startColor, endColor) => ({
  marginRight: "12px",
  padding: "10px 22px",
  background: `linear-gradient(90deg, ${startColor} 0%, ${endColor} 100%)`,
  color: "#fff",
  border: "none",
  borderRadius: "8px",
  fontWeight: "bold",
  boxShadow: `0 2px 8px ${startColor}33`,
  cursor: "pointer",
  transition: "transform 0.2s",
  marginBottom: "8px"
});

const teacherCardStyle = {
  padding: "16px",
  border: "1px solid #c7d2fe",
  borderRadius: "10px",
  minWidth: "220px",
  background: "#fff",
  boxShadow: "0 2px 8px #6366f133",
  transition: "box-shadow 0.2s, transform 0.2s",
  cursor: "pointer"
};

const classCardStyle = {
  padding: "16px",
  border: "1px solid #c7d2fe",
  borderRadius: "10px",
  minWidth: "120px",
  background: "#fff",
  boxShadow: "0 2px 8px #6366f133",
  fontWeight: "bold",
  fontSize: "17px",
  color: "#3730a3",
  transition: "box-shadow 0.2s, transform 0.2s",
  cursor: "pointer"
};

const scheduleSectionStyle = {
  marginBottom: "32px",
  background: "linear-gradient(135deg, #eef2ff 0%, #f8fafc 100%)",
  borderRadius: "16px",
  boxShadow: "0 4px 24px rgba(99,102,241,0.10)",
  padding: "32px 24px",
  border: "1px solid #c7d2fe"
};

const scheduleHeaderStyle = {
  fontSize: "26px",
  fontWeight: "bold",
  marginBottom: "24px",
  color: "#6366f1",
  textAlign: "center",
  letterSpacing: "1px",
  textShadow: "0 2px 8px #e0e7ff"
};

// Modal component
function Modal({ title, onClose, children }) {
  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
      <div className="bg-white rounded-lg shadow-lg p-6 w-96 max-h-[80vh] overflow-y-auto">
        <h3 className="font-bold text-lg mb-4">{title}</h3>
        {children}
        <button className="mt-4 px-3 py-1 bg-red-500 text-white rounded hover:bg-red-600" onClick={onClose}>Kapat</button>
      </div>
    </div>
  );
}
