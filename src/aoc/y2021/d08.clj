(ns aoc.y2021.d08
  (:require [clojure.set :as set]
            [clojure.string :as str]
            [net.cgrand.xforms :as x]))

;; part 1

(defn part-1 [input]
  (->> input
       str/split-lines
       (into [] (comp
                  (map #(str/split % #" \| " 2))
                  (map second)
                  (mapcat (partial re-seq #"\w+"))
                  (map count)
                  (filter #{2 3 4 7})))
       count))

;; part 2

(defn parse-segment [segment]
  (into [] (map set) (str/split segment #"\s+")))

(defn parse-line [line]
  (->> (str/split line #" \| " 2)
       (map parse-segment)))

(defn parse-input [input]
  (->> input
       str/split-lines
       (into [] (map parse-line))))

(defn sort-by-intersection [readings num]
  (sort-by (comp count #(set/intersection % num)) readings))

(defn solve-line [[readings [a b c d]]]
  (let [count->readings (into {} (x/by-key count (x/into [])) readings)
        one (get-in count->readings [2 0])
        seven (get-in count->readings [3 0])
        four (get-in count->readings [4 0])
        eight (get-in count->readings [7 0])
        two-three-five (get count->readings 5)
        zero-six-nine (get count->readings 6)
        [nine & zero-six] (reverse (sort-by-intersection zero-six-nine four))
        [six zero] (sort-by-intersection zero-six seven)
        [two & three-five] (sort-by-intersection two-three-five four)
        [five three] (sort-by-intersection three-five seven)
        reading->num {zero  0
                      one   1
                      two   2
                      three 3
                      four  4
                      five  5
                      six   6
                      seven 7
                      eight 8
                      nine  9}]
    (+ (* 1000 (reading->num a))
       (* 100 (reading->num b))
       (* 10 (reading->num c))
       (reading->num d))))

(defn part-2 [input]
  (->> input
       parse-input
       (transduce (map solve-line) +)))
