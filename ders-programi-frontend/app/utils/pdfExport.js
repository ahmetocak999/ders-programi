import jsPDF from "jspdf";
import autoTable from "jspdf-autotable";

// Türkçe karakterleri basitleştirme
const cleanText = (text) => 
  text
    .replace(/ç/g, "c")
    .replace(/ş/g, "s")
    .replace(/ğ/g, "g")
    .replace(/ı/g, "i")
    .replace(/ö/g, "o")
    .replace(/ü/g, "u")
    .replace(/Ç/g, "C")
    .replace(/Ş/g, "S")
    .replace(/Ğ/g, "G")
    .replace(/İ/g, "I")
    .replace(/Ö/g, "O")
    .replace(/Ü/g, "U");

export const exportSchedulePDF = (schedule, teachers, lessons, classes) => {
  if (!schedule || !teachers || !lessons || !classes) return;

  const doc = new jsPDF();

  const teacherMap = Object.fromEntries(
    teachers.map(t => [t.id, `${t.firstName} ${t.lastName || ""}`])
  );
  const lessonMap = Object.fromEntries(lessons.map(l => [l.id, l.name]));
  const classMap = Object.fromEntries(classes.map(c => [c.id, c.name]));

  const days = ["MONDAY","TUESDAY","WEDNESDAY","THURSDAY","FRIDAY"];
  const hours = Array.from(new Set(schedule.map(s => s.startTime))).sort();

  const tableBody = [["Saat / Gün", ...days]];

  hours.forEach(hour => {
    const row = [hour];
    days.forEach(day => {
      const cells = schedule.filter(s => s.day === day && s.startTime === hour);
      row.push(
        cells.length > 0
          ? cells.map(cell => 
              cleanText(`${lessonMap[cell.lessonId]} (${teacherMap[cell.teacherId]}) [${classMap[cell.classRoomId]}]`)
            ).join("\n")
          : "-"
      );
    });
    tableBody.push(row);
  });

  autoTable(doc, {
    startY: 20,
    head: [tableBody[0]],
    body: tableBody.slice(1),
    styles: { font: "helvetica", fontSize: 8, cellPadding: 2 }
  });

  doc.save("ders-programi.pdf");
};
