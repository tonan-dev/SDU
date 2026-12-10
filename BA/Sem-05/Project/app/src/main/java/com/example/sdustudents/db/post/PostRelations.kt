package com.example.sdustudents.db.post

import androidx.room.*
import com.example.sdustudents.db.comment.Comment
import com.example.sdustudents.db.tag.Tag
import com.example.sdustudents.db.vote.Vote

data class PostRelations(
    @Embedded val post: Post,

    @Relation(
        parentColumn = "postId",
        entityColumn = "postId"
    )
    val comments: List<Comment>,

    @Relation(
        parentColumn = "postId",
        entityColumn = "postId"
    )
    var votes: List<Vote>,

    @Relation(
        parentColumn = "postId",
        entityColumn = "tagId",
        associateBy = Junction(PostTagCrossRef::class)
    )
    val tags: List<Tag>
){
    fun getTotalVotes() : Int{
        var sum = 0
        for(vote in votes) {
            if(!vote.type) { sum-- }
            if(vote.type) { sum++ }
        }
        return sum
    }

    fun getTotalComments() : Int{
        return comments.size
    }

    class VotesTopComparator : Comparator<PostRelations>{
        override fun compare(o1: PostRelations, o2: PostRelations): Int {
            return o2.getTotalVotes().compareTo(o1.getTotalVotes())
        }
    }

    class DateComparator : Comparator<PostRelations>{
        override fun compare(o1: PostRelations, o2: PostRelations): Int {
            return o1.post.created.compareTo(o2.post.created)
        }
    }
}
