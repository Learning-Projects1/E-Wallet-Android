package com.hashpk.ewallet.helpers

object DateTimeParse {


    fun getDayMonthYear(dateTimeStamp : String):String{
        val array = dateTimeStamp.split("T").toTypedArray()
        return if(array.isNotEmpty()){
            val date = array[0].split("-").toTypedArray()
            if(date.size == 3){
                var dateToReturn :String = date[2]
                dateToReturn += try {
                    " ${getMonthFromNumber(date[1].toInt())}"
                } catch (e:Exception){
                    " ${date[1]}"
                }
                dateToReturn += " ${date[0]}"
                dateToReturn
            } else{
                array[0]
            }
        } else{
            ""
        }
    }

    fun getDayMonth(dateTimeStamp : String):String{
        val array = dateTimeStamp.split("T").toTypedArray()
        return if(array.isNotEmpty()){
            val date = array[0].split("-").toTypedArray()
            if(date.size == 3){
                var dateToReturn :String = try {
                    getMonthFromNumber(date[1].toInt())
                } catch (e:Exception){
                    date[1]
                }
                dateToReturn += " ${date[0]}"
                dateToReturn
            } else{
                array[0]
            }
        } else{
            ""
        }
    }

    fun getYear(dateTimeStamp : String):String{
        val array = dateTimeStamp.split("T").toTypedArray()
        return if(array.isNotEmpty()){
            val date = array[0].split("-").toTypedArray()
            if(date.size == 3){
                return date[0]
            } else{
                ""
            }
        } else{
            ""
        }
    }

    fun getMonth(dateTimeStamp : String):String{
        val array = dateTimeStamp.split("T").toTypedArray()
        return if(array.isNotEmpty()){
            val date = array[0].split("-").toTypedArray()
            if(date.size == 3){
                return try{
                    getMonthFromNumber(date[1].toInt())
                } catch (e:Exception){
                    date[1]
                }
            } else{
                ""
            }
        } else{
            ""
        }
    }

    fun getDay(dateTimeStamp : String):String{
        val array = dateTimeStamp.split("T").toTypedArray()
        return if(array.isNotEmpty()){
            val date = array[0].split("-").toTypedArray()
            if(date.size == 3){
                return date[2]
            } else{
                ""
            }
        } else{
            ""
        }
    }

    fun getHourMinutes(dateTimeStamp : String):String{
        val array = dateTimeStamp.split("T").toTypedArray()
        return if(array.isNotEmpty()){
            val time = array[1].split(":").toTypedArray()
            if(time.size == 3){
                var timeToReturn  = ""
                var isAm = true
                 try{
                    if (time[0].toInt() > 12) {
                        timeToReturn += ( time[0].toInt() - 12).toString()
                        isAm = time[0].toInt() < 12
                    } else {
                        timeToReturn += time[0]
                        isAm = time[0].toInt() < 12
                    }
                } catch(e:Exception){
                     timeToReturn += time[0]
                }
                timeToReturn += ":${time[1]}"
                timeToReturn += if(isAm){
                    " am"
                }
                else{
                    " pm"
                }
                return timeToReturn
            } else{
                array[1]
            }
        } else{
            ""
        }
    }

    private fun getMonthFromNumber(month : Int):String{
        return when (month) {
            1 -> {
                "Jan"
            }
            2 -> {
                "Feb"
            }
            3 -> {
                "Mar"
            }
            4 -> {
                "Apr"
            }
            5 -> {
                "May"
            }
            6 -> {
                "Jun"
            }
            7 -> {
                "Jul"
            }
            8 -> {
                "Aug"
            }
            9 -> {
                "Sep"
            }
            10 -> {
                "Oct"
            }
            11 -> {
                "Nov"
            }
            else -> {
                "Dec"
            }
        }
    }
}