"use client";

import React, { useState } from "react";

export default function ScheduleTable({ schedule, teachers, lessons, classes, selectedTeacherId, setSelectedTeacherId }) {
  if (!teachers.length || !lessons.length || !classes.length) {
    return <p className="text-center mt-4 text-gray-500">Veriler yükleniyor...</p>;
  }

  const days = ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"];

  // ID → isim mapleri
  const teacherMap = Object.fromEntries(teachers.map(t => [t.id, `${t.firstName} ${t.lastName}`]));
  const lessonMap = Object.fromEntries(lessons.map(l => [l.id, l.name]));
  const classMap = Object.fromEntries(classes.map(c => [c.id, c.name]));

  // Renkler
  const lessonColors = [
    "border-indigo-500 bg-indigo-50",
    "border-green-500 bg-green-50",
    "border-yellow-500 bg-yellow-50",
    "border-pink-500 bg-pink-50",
    "border-purple-500 bg-purple-50",
    "border-red-500 bg-red-50",
    "border-blue-500 bg-blue-50",
    "border-teal-500 bg-teal-50"
  ];
  const getColorByLesson = (lessonId) => lessonColors[lessonId % lessonColors.length];

  // Tüm dersleri saatlik bloklara ayır
  const hourlySchedule = [];
  schedule.forEach(s => {
    let time = s.startTime;
    const start = parseTime(s.startTime);
    const end = parseTime(s.endTime);
    let current = new Date(start);
    while (current < end) {
      const nextHour = new Date(current);
      nextHour.setHours(current.getHours() + 1);
      hourlySchedule.push({
        ...s,
        startTime: formatTime(current),
        endTime: formatTime(nextHour)
      });
      current = nextHour;
    }
  });

  // schedule maplenmiş hali (day → startTime → cell array)
  const scheduleMap = {};
  hourlySchedule.forEach(s => {
    if (!scheduleMap[s.day]) scheduleMap[s.day] = {};
    if (!scheduleMap[s.day][s.startTime]) scheduleMap[s.day][s.startTime] = [];
    scheduleMap[s.day][s.startTime].push(s);
  });

  // Tüm saatleri sırala
  const hours = Array.from(new Set(hourlySchedule.map(s => s.startTime))).sort((a, b) => a.localeCompare(b));

  return (
    <div className="overflow-x-auto mt-6">
      <table className="min-w-full border border-gray-300 border-collapse text-center">
        <thead className="bg-indigo-100">
          <tr>
            <th className="border border-gray-300 p-2">Saat / Gün</th>
            {days.map(day => (
              <th key={day} className="border border-gray-300 p-2">{day}</th>
            ))}
          </tr>
        </thead>
        <tbody>
          {hours.map(hour => (
            <tr key={hour}>
              <td className="border border-gray-300 p-3 font-semibold bg-indigo-50 text-indigo-700">{hour} - {formatNextHour(hour)}</td>
              {days.map(day => {
                const cells = scheduleMap[day]?.[hour] || [];
                return (
                  <td key={day} className={`border border-gray-300 p-2 align-top ${cells.length === 0 ? "bg-gray-50" : ""}`}>
                    {cells.length > 0 ? (
                      <div className="flex flex-col gap-2 items-center">
                        {cells.map((cell, index) => {
                          const isSelected = selectedTeacherId === cell.teacherId;
                          return (
                            <div
                              key={cell.id ?? `${day}-${hour}-${index}`}
                              className={`p-2 rounded-lg shadow-md border-l-4 ${getColorByLesson(cell.lessonId)} w-full cursor-pointer`}
                              style={{ background: "#fff", display: "flex", flexDirection: "column", alignItems: "flex-start", gap: "2px" }}
                              onClick={() => setSelectedTeacherId(isSelected ? null : cell.teacherId)}
                            >
                              <div className="font-semibold text-indigo-700">{lessonMap[cell.lessonId]}</div>
                              <div className="text-gray-700 text-sm">{teacherMap[cell.teacherId]}</div>
                              <div className="text-gray-500 text-xs">{classMap[cell.classRoomId]}</div>
                            </div>
                          );
                        })}
                      </div>
                    ) : (
                      <span className="text-gray-300">—</span>
                    )}
                  </td>
                );
              })}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );

  // Yardımcı fonksiyonlar
  function parseTime(timeStr) {
    const [hours, minutes, seconds] = timeStr.split(":").map(Number);
    const d = new Date();
    d.setHours(hours, minutes, seconds, 0);
    return d;
  }

  function formatTime(date) {
    return date.toTimeString().split(" ")[0];
  }

  function formatNextHour(timeStr) {
    const d = parseTime(timeStr);
    d.setHours(d.getHours() + 1);
    return formatTime(d);
  }
}
