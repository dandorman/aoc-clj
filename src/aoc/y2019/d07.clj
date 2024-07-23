(ns aoc.y2019.d07
  (:require
    [aoc.y2019.intcode :as intcode]
    [clojure.core.async :as a :refer [<!! >!! <! >!]]))

(defn run-amp [program phase-setting input-signal]
  (let [inputs (atom [phase-setting input-signal])]
    (intcode/output program :input-fn (fn []
                                        (let [input (first @inputs)]
                                          (swap! inputs next)
                                          input)))))

(defn run-amps [program phase-settings]
  (reduce (fn [input-signal phase-setting]
            (run-amp program phase-setting input-signal))
          0
          phase-settings))

(defn part-1 [input]
  (let [program (intcode/parse-input input)]
    (apply max
           (for [a (range 5)
                 b (range 5)
                 c (range 5)
                 d (range 5)
                 e (range 5)
                 :when (= (count (hash-set a b c d e)) 5)]
             (run-amps program [a b c d e])))))

(defn program-with-channel [program in out]
  (a/thread
    (intcode/execute program
                     :input-fn (fn [] (<!! in))
                     :output-fn (fn [val] (>!! out val)))
    (a/close! out)))

(defn run-amps-with-channels [program [a b c d e]]
  (let [a-chan (a/chan)
        b-chan (a/chan)
        c-chan (a/chan)
        d-chan (a/chan)
        e-chan (a/chan)
        a-amp (program-with-channel program a-chan b-chan)
        _ (program-with-channel program b-chan c-chan)
        _ (program-with-channel program c-chan d-chan)
        _ (program-with-channel program d-chan e-chan)
        _ (program-with-channel program e-chan a-chan)]
    (a/go
      (>! a-chan a)
      (>! b-chan b)
      (>! c-chan c)
      (>! d-chan d)
      (>! e-chan e)
      (>! a-chan 0))
    (<!! a-amp)
    (<!! a-chan)))

(defn part-2 [input]
  (let [program (intcode/parse-input input)]
    (apply max
           (for [a (range 5 10)
                 b (range 5 10)
                 c (range 5 10)
                 d (range 5 10)
                 e (range 5 10)
                 :when (= (count (hash-set a b c d e)) 5)]
             (run-amps-with-channels program [a b c d e])))))
