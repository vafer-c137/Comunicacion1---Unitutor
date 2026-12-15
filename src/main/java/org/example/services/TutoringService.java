package org.example.services;

import org.example.models.GroupTutoring;
import org.example.models.IndividualTutoring;
import org.example.models.Subject;
import org.example.models.TutoringSession;
import org.example.models.TutoringSession.Kind;
import org.example.repositories.GroupTutoringRepository;
import org.example.repositories.IndividualTutoringRepository;
import org.example.repositories.SubjectRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Combines the repositories into the data the graphical interface needs. Safe to call from background threads. */
public class TutoringService {

    private volatile Map<Integer, Subject> subjects = Map.of();

    public List<Subject> loadSubjects() {
        Map<Integer, Subject> loaded = new LinkedHashMap<>();
        for (Subject subject : SubjectRepository.getAll()) {
            loaded.put(subject.id(), subject);
        }
        subjects = loaded;
        return new ArrayList<>(loaded.values());
    }

    public List<Subject> subjects() {
        return new ArrayList<>(subjects.values());
    }

    public String subjectName(int subjectId) {
        Subject subject = subjects.get(subjectId);
        return subject != null ? subject.name() : "Materia #" + subjectId;
    }

    /** Future sessions the student can still join. */
    public List<TutoringSession> available(int studentId) {
        List<TutoringSession> sessions = new ArrayList<>();
        IndividualTutoringRepository.getAllAvailableTutorings().forEach(t -> sessions.add(map(t)));
        GroupTutoringRepository.getAvalibleTutoring(studentId).forEach(t -> sessions.add(map(t)));
        sessions.sort(Comparator.comparing(TutoringSession::dateTime));
        return sessions;
    }

    /** Every session the student is enrolled in, past and future. */
    public List<TutoringSession> enrolled(int studentId) {
        List<TutoringSession> sessions = new ArrayList<>();
        IndividualTutoringRepository.getIndividualTutoring(studentId).forEach(t -> sessions.add(map(t)));
        GroupTutoringRepository.getGroupalTutoring(studentId).forEach(t -> sessions.add(map(t)));
        sessions.sort(Comparator.comparing(TutoringSession::dateTime));
        return sessions;
    }

    public boolean enroll(TutoringSession session, int studentId) {
        return session.kind() == Kind.INDIVIDUAL
                ? IndividualTutoringRepository.enrollTutoring(session.id(), studentId)
                : GroupTutoringRepository.enrrollTutoring(session.id(), studentId);
    }

    public boolean cancel(TutoringSession session, int studentId) {
        return session.kind() == Kind.INDIVIDUAL
                ? IndividualTutoringRepository.cancelIndividual(session.id(), studentId)
                : GroupTutoringRepository.cancelGroupal(session.id(), studentId);
    }

    private TutoringSession map(IndividualTutoring t) {
        return new TutoringSession(t.idTutoring, Kind.INDIVIDUAL, t.tutorName, t.tutoringSubject,
                subjectName(t.tutoringSubject), parse(t.tutoringDate), t.type, 1);
    }

    private TutoringSession map(GroupTutoring t) {
        return new TutoringSession(t.idTutoring, Kind.GROUP, t.tutorName, t.tutoringSubject,
                subjectName(t.tutoringSubject), parse(t.tutoringDate), t.type, t.spots);
    }

    static LocalDateTime parse(String raw) {
        String value = raw.trim().replace(' ', 'T');
        int fraction = value.indexOf('.');
        if (fraction > 0) {
            value = value.substring(0, fraction);
        }
        return LocalDateTime.parse(value);
    }
}
