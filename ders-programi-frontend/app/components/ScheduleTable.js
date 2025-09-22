"use client";

import React, { useState } from "react";

export default function ScheduleTable({ schedule, teachers, lessons, classes, selectedTeacherId, setSelectedTeacherId }) {
  if (!teachers.length || !lessons.length || !classes.length) {
    return <p className="text-center mt-4 text-gray-500">Veriler yükleniyor...</p>;
  }

  const days = ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"];

  // Map oluştur (ID → isim)
  const teacherMap = Object.fromEntries(teachers.map(t => [t.id, `${t.firstName} ${t.lastName}`]));
  const lessonMap = Object.fromEntries(lessons.map(l => [l.id, l.name]));
  const classMap = Object.fromEntries(classes.map(c => [c.id, c.name]));

  // Renkler ve fonksiyon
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

  // Backend’den gelen startTime’lar veya default saatler
  const hours = schedule.length
    ? Array.from(new Set(schedule.map(s => s.startTime))).sort((a, b) => a.localeCompare(b))
    : Array.from({ length: 9 }, (_, i) => `${8 + i}:00:00`);

  // Schedule maplenmiş hali (day → startTime → cell array)
  const scheduleMap = {};
  schedule.forEach(s => {
    if (!scheduleMap[s.day]) scheduleMap[s.day] = {};
    if (!scheduleMap[s.day][s.startTime]) scheduleMap[s.day][s.startTime] = [];
    scheduleMap[s.day][s.startTime].push(s);
  });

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
          {hours.map(hour => {
            const firstCell = days
              .map(day => scheduleMap[day]?.[hour]?.[0])
              .find(cell => cell);

            const endTime = firstCell ? firstCell.endTime : "";
            return (
              <tr key={hour}>
                <td className="border border-gray-300 p-3 font-semibold bg-indigo-50 text-indigo-700">
                  {hour} {endTime ? `- ${endTime}` : ""}
                </td>
                {days.map(day => {
                  const cells = scheduleMap[day]?.[hour] || [];
                  return (
                    <td
                      key={day}
                      className={`border border-gray-300 p-2 align-top ${cells.length === 0 ? "bg-gray-50" : ""}`}
                    >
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

                                {/* Duty Schedules */}
                                {isSelected && teachers.find(t => t.id === cell.teacherId)?.dutySchedules?.length > 0 && (
                                  <ul className="mt-1 text-gray-400 text-xs">
                                    {teachers.find(t => t.id === cell.teacherId).dutySchedules.map(ds => (
                                      <li key={ds.id}>{ds.day}: {ds.startTime} - {ds.endTime}</li>
                                    ))}
                                  </ul>
                                )}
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
            );
          })}
        </tbody>
      </table>
    </div>
  );
}
