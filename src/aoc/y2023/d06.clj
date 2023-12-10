(ns aoc.y2023.d06
  (:require
    [clojure.edn :as edn]
    [clojure.math :as math]
    [clojure.string :as str]))

;;
;; part 1
;;

(defn parse-line [line]
  (let [[_ & numbers] (str/split line #"\s+")]
    (mapv #(Long/parseLong %) numbers)))

(defn parse-input [input]
  (let [[record-times distances] (->> input
                                      str/split-lines
                                      (mapv parse-line))]
    (mapv vector record-times distances)))

(defn find-winners [[record-time distance]]
  (for [held-ms (range 1 record-time)
        :let [traveled (* held-ms (- record-time held-ms))]
        :when (< distance traveled)]
    traveled))

(defn part-1 [input]
  (let [races (parse-input input)
        winners (mapv find-winners races)]
    (transduce (map count) * winners)))

;;
;; part 2
;;

(defn parse-line-2 [line]
  (let [[_ & numbers] (str/split line #"\s+")]
    (edn/read-string (str/join numbers))))

(defn parse-input-2 [input]
  (->> input
       str/split-lines
       (mapv parse-line-2)))

(defn part-2 [input]
  (let [[record-time distance] (parse-input-2 input)]
    (loop [upper record-time
           lower 0]
      (let [n (math/round (/ (+ lower upper) 2))
            m (- record-time n)]
        (if (= n upper)
          (inc (- (- record-time n) n))
          (if (< distance (* m n))
            (recur n lower)
            (recur upper n)))))))
