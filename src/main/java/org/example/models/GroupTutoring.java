package org.example.models;

public class GroupTutoring {
    public int idTutoring;
    public String tutorName;
    public String tutoringDate;
    public int tutoringSubject;
    public int spots;
    public String type;


    public GroupTutoring(int idTutoring, String tutorName, String tutoringDate, int tutoringSubject, int spots, String type){
        this.idTutoring = idTutoring;
        this.tutorName = tutorName;
        this.tutoringDate = tutoringDate;
        this.tutoringSubject = tutoringSubject;
        this.spots = spots;
        this.type = type;
    }

    @Override
    public String toString() {
        return "{ ID Tutoring: " + this.idTutoring + " | Tutor: " + this.tutorName + " | Date: "+ this.tutoringDate + " | subject: " + this.tutoringSubject + " | quotas: " +this.spots +" | type: " +this.type+" }";
    }

    public String getDate(){
        return this.tutoringDate;
    }
}
