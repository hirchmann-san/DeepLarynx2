(ns reservation-validator.routes
  (:require [compojure.core :refer [defroutes GET POST]]
            [compojure.route :as route])
  (:import [java.time Duration LocalDateTime]))

(defn health-response []
  {:status 200
   :body {:status "ok"}})

(defn parse-time [value]
  (LocalDateTime/parse value))

(defn valid-time-range? [^LocalDateTime start-time ^LocalDateTime end-time]
  (.isBefore start-time end-time))

(defn duration-minutes [^LocalDateTime start-time ^LocalDateTime end-time]
  (.toMinutes (Duration/between start-time end-time)))

(defn duration-valid? [^LocalDateTime start-time ^LocalDateTime end-time max-hours]
  (<= (duration-minutes start-time end-time) (* max-hours 60)))

(defn room-available? [room-status]
  (= "AVAILABLE" room-status))

(defn active-reservation? [reservation]
  (= "ACTIVE" (:status reservation)))

(defn parse-existing-reservation [reservation]
  (assoc reservation
         :parsed-start-time (parse-time (:startTime reservation))
         :parsed-end-time (parse-time (:endTime reservation))))

(defn active-reservations [reservations]
  (->> reservations
       (filter active-reservation?)
       (map parse-existing-reservation)))

(defn overlaps? [^LocalDateTime new-start ^LocalDateTime new-end existing-reservation]
  (and (.isBefore new-start (:parsed-end-time existing-reservation))
       (.isAfter new-end (:parsed-start-time existing-reservation))))

(defn has-conflict? [^LocalDateTime new-start ^LocalDateTime new-end reservations]
  (loop [remaining-reservations (seq (active-reservations reservations))]
    (cond
      (nil? remaining-reservations) false
      (overlaps? new-start new-end (first remaining-reservations)) true
      :else (recur (next remaining-reservations)))))

(defn first-failing-reason [checks]
  (reduce
   (fn [reason check]
     (if reason
       reason
       (when-not ((:valid? check))
         (:reason check))))
   nil
   checks))

(defn validation-response [reason]
  (if reason
    {:valid false
     :reason reason}
    {:valid true
     :reason nil}))

(defn validate-reservation [reservation]
  (let [start-time (parse-time (:startTime reservation))
        end-time (parse-time (:endTime reservation))
        max-reservation-hours (or (:maxReservationHours reservation) 4)
        existing-reservations (or (:existingReservations reservation) [])
        checks [{:valid? #(valid-time-range? start-time end-time)
                 :reason "Start time must be before end time"}
                {:valid? #(duration-valid? start-time end-time max-reservation-hours)
                 :reason (str "Reservation duration cannot exceed " max-reservation-hours " hours")}
                {:valid? #(room-available? (:roomStatus reservation))
                 :reason "Room is not available"}
                {:valid? #(not (has-conflict? start-time end-time existing-reservations))
                 :reason "Room already reserved in this time range"}]]
    (validation-response (first-failing-reason checks))))

(defn validate-reservation-response [request]
  {:status 200
   :body (validate-reservation (:body request))})

(defroutes app-routes
  (GET "/health" [] (health-response))
  (POST "/validate-reservation" request (validate-reservation-response request))
  (route/not-found {:status 404
                    :body {:error "Not found"}}))
