(ns aoc.y2020.d25
  (:require [clojure.set :as set]))

(defn transform [subject-number loop-size]
  (reduce (fn [v _] (mod (* v subject-number) 20201227)) 1 (range loop-size)))

(defn part-1
  ([card-key door-key]
   (part-1 card-key door-key 20201227))
  ([card-key door-key max-loop-size]
   (let [loop-size->public-key (reduce #(assoc %1 %2 (mod (* 7 (get %1 (dec %2))) 20201227))
                                       {1 7}
                                       (range 2 max-loop-size))
         public-key->loop-size (set/map-invert loop-size->public-key)]
     (transform card-key (public-key->loop-size door-key)))))
