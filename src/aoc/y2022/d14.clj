(ns aoc.y2022.d14
  (:require
    [clojure.edn :as edn]
    [clojure.string :as str]))

(defn lines [input]
  (->> (str/split input #" -> ")
       (map #(edn/read-string (str \[ % \])))
       (partition 2 1)))

(defn line-range [& args]
  (let [[start end] (sort args)]
    (range start (inc end))))

(defn add-line [m [[start-x start-y] [end-x end-y]]]
  (reduce #(assoc %1 %2 \#)
          m
          (for [x (line-range start-x end-x)
                y (line-range start-y end-y)]
            [x y])))

(defn add-lines [m lines]
  (reduce add-line m lines))

(defn parse-input [input]
  (->> input
       str/split-lines
       (map lines)
       (reduce add-lines {})))

(def minmax (juxt (partial apply min) (partial apply max)))

(defn render [{:keys [cave sand]}]
  (let [[xs ys] (->> cave keys ((juxt (partial map first) (partial map second))))
        [min-x max-x] (minmax xs)
        [min-y max-y] (minmax ys)]
    (doseq [y (range min-y (inc max-y))]
      (doseq [x (range min-x (inc max-x))
              :let [point [x y]]]
        (if (= point sand)
          (print \+)
          (print (get cave point \.))))
      (println))))

(defn cave-get [{:keys [cave floor] :or {floor ##Inf}} [_ y :as pos]]
  (if (= y floor)
    \#
    (get cave pos)))

(defn move-sand [{[sand-x sand-y :as sand] :sand :keys [max-y] :or {max-y ##Inf} :as state}]
  (if (< max-y sand-y)
    (-> state
        (assoc :stable true)
        (dissoc :sand))
    (let [below [sand-x (inc sand-y)]]
      (if (cave-get state below)
        (let [below-left [(dec sand-x) (inc sand-y)]
              below-right [(inc sand-x) (inc sand-y)]]
          (cond
            (and (cave-get state below-left) (cave-get state below-right))
            (-> state
                (assoc-in [:cave sand] \o)
                (update :total (fnil inc 0))
                (dissoc :sand))

            (cave-get state below-left)
            (-> state
                (assoc :sand below-right))

            :else
            (-> state
                (assoc :sand below-left))))
        (-> state
            (assoc :sand below))))))

(defn drop-sand [state]
  (let [state (assoc state :sand [500 0])]
    (->> state
         (iterate move-sand)
         (drop-while :sand)
         first)))

(defn part-1 [input]
  (let [cave (parse-input input)
        max-y (->> cave keys (map second) (apply max))
        state {:cave cave :sand [500 0] :max-y max-y}]
    (->> state
         (iterate drop-sand)
         (drop-while (complement :stable))
         first
         :total)))

(defn part-2 [input]
  (let [cave (parse-input input)
        max-y (->> cave keys (map second) (apply max))
        state {:cave cave :sand [500 0] :floor (+ max-y 2)}]
    (->> state
         (iterate drop-sand)
         (drop-while #(not= (get-in % [:cave [500 0]]) \o))
         first
         :total)))
