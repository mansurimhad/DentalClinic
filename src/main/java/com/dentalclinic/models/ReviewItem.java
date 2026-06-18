package com.dentalclinic.models;

public class ReviewItem {
    private String userFullName;
    private int rating;
    private String comment;
    private String reviewDate;

    public ReviewItem(String userFullName, int rating, String comment, String reviewDate) {
        this.userFullName = userFullName;
        this.rating = rating;
        this.comment = comment;
        this.reviewDate = reviewDate;
    }

    @Override
    public String toString() {
        String stars = "⭐".repeat(rating);
        return userFullName + " (" + reviewDate + ")\n" +
                stars + "\n" +
                (comment == null || comment.isEmpty() ? "[Без комментария]" : comment) + "\n";
    }
}