(ns aoc.y2024.d13
  (:require
    [aoc.util :as u]))

(defn parse-line [line]
  (let [[x y] (->> line
                   (re-matches #".+?(\d+).+?(\d+)")
                   (drop 1)
                   (mapv ^[String] Long/parseLong))]
    {:x x :y y}))

(defn parse-block [lines]
  (let [[a b prize] (map parse-line lines)]
    {:a a
     :b b
     :prize prize}))

(defn parse-input [input]
  (->> input
       u/contiguous-lines
       (mapv parse-block)))

(defn solve-machine [{:keys [a b prize]}]
  (let [solutions (for [a-presses (range 100)
                        b-presses (range 100)
                        :let [location {:x (+ (* a-presses (:x a))
                                              (* b-presses (:x b)))
                                        :y (+ (* a-presses (:y a))
                                              (* b-presses (:y b)))}]
                        :when (= location prize)]
                    (+ (* 3 a-presses) b-presses))]
    (when (seq solutions)
      (apply min solutions))))

(defn part-1 [input]
  (let [machines (parse-input input)]
    (transduce (keep solve-machine) + machines)))

(defn a-presses [{:keys [a b prize]}]
  (let [presses (/ (- (:x prize) (/ (* (:x b) (:y prize)) (:y b)))
                   (- (:x a) (/ (* (:x b) (:y a)) (:y b))))]
    (println presses (type presses) #_(instance? clojure.lang.BigInt presses))
    (when-not (instance? clojure.lang.Ratio presses) presses)))

(defn b-presses [{:keys [a b prize]} a-presses]
  (when a-presses
    (/ (- (:y prize) (* (:y a) a-presses))
       (:y b))))

(defn part-2 [input]
  (->> input
       parse-input
       (map #(-> %
                 (update-in [:prize :x] + 10000000000000)
                 (update-in [:prize :y] + 10000000000000)))
       (keep (fn [machine]
               (let [a (a-presses machine)
                     b (b-presses machine a)]
                 (when a (+ (* 3 a) b)))))
       (reduce +)))

(comment
  (require 'hashp.core)
  (require '[aoc.util :as u])
  (let [in (u/input 2024 13 #_"example")
        machine (nth (parse-input in) 0)]
    #_(->> machine a-presses (b-presses machine))
    (part-2 in)
    #_(parse-input in)))
