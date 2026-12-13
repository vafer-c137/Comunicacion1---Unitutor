package org.example.models;

public class IndividualTutoring {

    public int idTutoring;
    public String tutorName;
    public String tutoringDate;
    public int tutoringSubject;
    public boolean status;
    public String type;


    public IndividualTutoring(int idTutoring, String tutorName, String tutoringDate, int tutoringSubject,boolean status, String type){
        this.idTutoring = idTutoring;
        this.tutorName = tutorName;
        this.tutoringDate = tutoringDate;
        this.tutoringSubject = tutoringSubject;
        this.status = status;
        this.type = type;
    }

    @Override
    public String toString() {
        return "{ ID Tutoring: " + this.idTutoring + " | Tutor: " + this.tutorName + " | Date: "+ this.tutoringDate + " | Subject: " + this.tutoringSubject +" | type: " + this.type + " }";
    }

    public String getDate(){
        return this.tutoringDate;
    }

}
