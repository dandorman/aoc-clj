(ns aoc.y2021.d25
  (:require [clojure.string :as str]))

(defn coords [grid]
  (for [row (range (count grid))
        col (range (count (nth grid row)))]
    [row col]))

(defn parse-input [input]
  (let [grid (->> input
                  str/split-lines
                  (mapv vec))]
    (reduce (fn [state coord]
              (case (get-in grid coord)
                \> (update state :ef conj coord)
                \v (update state :sf conj coord)
                state))
            {:ef #{} :sf #{} :width (count (first grid)) :height (count grid)}
            (coords grid))))

(defn move-east [{:keys [sf width] :as state}]
  (update state :ef (fn [ef]
                      (->> ef
                           (reduce (fn [ef' [r c :as here]]
                                     (let [there [r (mod (inc c) width)]]
                                       (if (or (ef there) (sf there))
                                         ef'
                                         (-> ef' (disj! here) (conj! there)))))
                                   (transient ef))
                           persistent!))))

(defn move-south [{:keys [ef height] :as state}]
  (update state :sf (fn [sf]
                      (->> sf
                           (reduce (fn [sf' [r c :as here]]
                                     (let [there [(mod (inc r) height) c]]
                                       (if (or (ef there) (sf there))
                                         sf'
                                         (-> sf' (disj! here) (conj! there)))))
                                   (transient sf))
                           persistent!))))

(defn step [state]
  (->> state
       move-east
       move-south))

(defn render [{:keys [ef sf height width]}]
  (doseq [row (range height)]
    (doseq [col (range width)]
      (let [coord [row col]]
        (cond
          (ef coord) (print \>)
          (sf coord) (print \v)
          :else (print \.))))
    (println)))

(defn part-1 [input]
  (let [state (parse-input input)]
    (->> state
         (iterate step)
         (partition 2 1)
         (take-while (fn [[s1 s2]] (not= s1 s2)))
         count
         inc)))
