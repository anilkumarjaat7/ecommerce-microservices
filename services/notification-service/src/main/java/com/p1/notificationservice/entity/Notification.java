package com.p1.notificationservice.entity;
import jakarta.persistence.*;
import jakarta.persistence.Column;
@Entity
@Table(name="notifications", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"event_id", "channel"})
})
public class Notification {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="event_id") private String eventId;
    @Column(nullable=false) private String userId;
    @Column(nullable=false) private String type;
    @Column(nullable=false, length=2000) private String message;
    @Column(nullable=false) private String channel = "LOG";
 public Notification() {}
 public Notification(String userId,String type,String message){this.userId=userId;this.type=type;this.message=message;this.channel="LOG";}
 public Notification(String eventId,String userId,String type,String message,String channel){this.eventId=eventId;this.userId=userId;this.type=type;this.message=message;this.channel=channel;}
 public Long getId(){return id;}
 public String getEventId(){return eventId;} public void setEventId(String value){this.eventId=value;}
 public String getUserId(){return userId;} public void setUserId(String value){this.userId=value;}
 public String getType(){return type;} public void setType(String value){this.type=value;}
 public String getMessage(){return message;} public void setMessage(String value){this.message=value;}
 public String getChannel(){return channel;} public void setChannel(String value){this.channel=value;}
}
