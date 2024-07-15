(ns aoc.y2019.d04
  (:require
    [aoc.util :as u]
    [clojure.string :as str]))

(defn parse-input [input]
  (-> input
      str/trim
      (str/split #"-")
      (->> (map #(Long/parseLong %)))
      vec))

(defn part-1 [input]
  (let [[start end] (parse-input input)]
    (->> (range start (inc end))
         (filter (fn [number]
                   (let [[a b c d e f] (u/digits number)]
                     (and (<= a b c d e f)
                          (or (= a b)
                              (= b c)
                              (= c d)
                              (= d e)
                              (= e f))))))
         count)))

(defn has-two? [digits]
  (loop [idx 1
         cnt 1
         prev (first digits)]
    (if (< idx (count digits))
      (let [curr (nth digits idx)]
        (if (= curr prev)
          (recur (inc idx) (inc cnt) curr)
          (if (= cnt 2)
            true ; early exit if we know we have a group of exactly 2
            (recur (inc idx) 1 curr))))
      (= cnt 2))))

(defn part-2 [input]
  (let [[start end] (parse-input input)]
    (->> (range start (inc end))
         (filter (fn [number]
                   (let [[a b c d e f :as digits] (u/digits number)]
                     (and (<= a b c d e f)
                          (has-two? digits)))))
         count)))
