(ns aoc.y2022.d17
  (:require
    [clojure.string :as str]))

(def dash
  #{[0 0] [1 0] [2 0] [3 0]})

(def plus
  #{      [1 2]
    [0 1] [1 1] [2 1]
          [1 0]})

(def el
  #{            [2 2]
                [2 1]
    [0 0] [1 0] [2 0]})

(def pipe
  #{[0 3]
    [0 2]
    [0 1]
    [0 0]})

(def square
  #{[0 1] [1 1]
    [0 0] [1 0]})

(def rocks [dash plus el pipe square])

(defn valid-placement? [cave rock]
  (and (not-any? cave rock)
       (every? #(and (< -1 (first %) 7)) rock)))

(defn jet-rock [{:keys [cave active-rock jets] :as state}]
  (let [jet (first jets)
        active-rock? (into #{}
                           (if (= jet \<)
                             (map #(update % 0 dec))
                             (map #(update % 0 inc)))
                           active-rock)
        active-rock (if (valid-placement? cave active-rock?)
                      active-rock?
                      active-rock)]
    (-> state
        (assoc! :active-rock active-rock)
        (assoc! :jets (rest jets)))))

(defn can-drop? [cave rock]
  (and (not-any? cave rock)
       (every? #(<= 0 (nth % 1)) rock)))

(defn drop-rock [{:keys [cave active-rock] :as state}]
  (let [active-rock? (into #{}
                           (map (fn [[x y]] [x (dec y)]))
                           active-rock)]
    (if (can-drop? cave active-rock?)
      (assoc! state :active-rock active-rock?)
      (-> state
          (assoc! :cave (into cave active-rock))
          (assoc! :settled? true)))))

(defn settle-rock [{:keys [rocks stack-height] :or {stack-height -1} :as state}]
  (let [rock-offsets (first rocks)
        active-rock (into
                      #{}
                      (map (fn [[x-offset y-offset]]
                             [(+ 2 x-offset)
                              (+ stack-height 4 y-offset)]))
                      rock-offsets)
        state (assoc! state :active-rock active-rock)
        state (->> state
                   (iterate (comp drop-rock jet-rock))
                   (drop-while (complement :settled?))
                   first)]
    (-> state
        (assoc! :stack-height (apply max stack-height (map #(nth % 1) (:active-rock state))))
        (dissoc! :active-rock)
        (dissoc! :settled?)
        (assoc! :rocks (rest rocks)))))

(defn render [{:keys [active-rock cave] :or {cave #{} active-rock #{}} :as state}]
  (let [height (cond
                 (seq active-rock)
                 (->> active-rock (map #(nth % 1)) (apply max))

                 (seq cave)
                 (->> cave (map #(nth % 1)) (apply max))

                 :else
                 0)]
    (doseq [y (range height -1 -1)]
      (print \|)
      (doseq [x (range 0 7)]
        (cond
          (active-rock [x y])
          (print \@)

          (cave [x y])
          (print \#)

          :else
          (print \.)))
      (println \|))
    (println "+-------+"))
  state)

(defn render! [state]
  (render state)
  nil)

(defn part-1 [input]
  (let [jets (-> input str/trim-newline seq)
        state {:jets (cycle jets)
               :rocks (cycle rocks)
               :cave #{}}]
    (->> state
         transient
         (iterate settle-rock)
         (drop 2022)
         first
         :stack-height
         inc)))

(defn part-2 [input]
  (let [jets (-> input str/trim-newline seq)
        state {:jets (cycle jets)
               :rocks (cycle rocks)
               :cave #{}}]
    (->> state
         transient
         (iterate settle-rock)
         (drop 1000000000000)
         first
         :stack-height
         inc)))

(comment
  (let [rock (first rocks)
        rock2 (first (rest rocks))]
    rock2)
  (require '[aoc.util :as u])
  (require '[clj-async-profiler.core :as prof])
  (render! {:cave #{[2 3]}})
  (part-1 (u/input 2022 17 "example"))
  (part-2 (u/input 2022 17 #_"example"))
  (prof/profile (part-1 (u/input 2022 17 "example")))
  (prof/profile (part-2 (u/input 2022 17 "example")))
  (prof/serve-ui 8080))
